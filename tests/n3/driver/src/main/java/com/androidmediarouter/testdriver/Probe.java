package com.androidmediarouter.testdriver;

import android.app.Instrumentation;
import android.media.MediaMetadata;
import android.media.session.*;
import android.os.*;
import android.util.Log;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import static android.media.MediaMetadata.*;
import static android.media.session.PlaybackState.*;
import static org.junit.Assert.*;

public final class Probe extends Instrumentation {
    private static final String SIM = "com.spotify.music";
    private static final String APP = "com.androidmediarouter.app";
    private final Handler main = new Handler(Looper.getMainLooper());
    private final StringBuilder trace = new StringBuilder();
    private volatile boolean metadataChanged, destroyed;
    private MediaController target;

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        int code = 0;
        try {
            getUiAutomation().adoptShellPermissionIdentity("android.permission.MEDIA_CONTENT_CONTROL");
            exercise();
            trace.append("N3_PASS");
            code = -1;
        } catch (Throwable error) {
            trace.append(Log.getStackTraceString(error));
        } finally {
            getUiAutomation().dropShellPermissionIdentity();
        }
        result.putString("stream", trace.toString());
        finish(code, result);
    }

    private List<MediaController> sessions(String pkg) {
        MediaSessionManager manager = getContext().getSystemService(MediaSessionManager.class);
        List<MediaController> matches = new ArrayList<>();
        for (MediaController c : manager.getActiveSessions(null))
            if (pkg.equals(c.getPackageName())) matches.add(c);
        return matches;
    }

    private MediaController unique(String pkg) {
        List<MediaController> matches = sessions(pkg);
        assertEquals(pkg, 1, matches.size());
        return matches.get(0);
    }

    private void await(String label, BooleanSupplier condition) throws Exception {
        long end = SystemClock.elapsedRealtime() + 32000;
        while (!condition.getAsBoolean()) {
            if (SystemClock.elapsedRealtime() >= end) fail(label);
            TimeUnit.MILLISECONDS.sleep(50);
        }
    }

    private List<String> call(String name, int value) throws Exception {
        Bundle args = new Bundle();
        args.putInt("value", value);
        CompletableFuture<Bundle> response = new CompletableFuture<>();
        target.sendCommand(name, args, new ResultReceiver(main) {
            @Override protected void onReceiveResult(int code, Bundle data) {
                if (code == 0) response.complete(data);
                else response.completeExceptionally(new IllegalArgumentException(name));
            }
        });
        return response.get(3, TimeUnit.SECONDS).getStringArrayList("events");
    }

    private void check(String... names) throws Exception {
        await(Arrays.toString(names), () -> {
            try { return call("read", 0).size() >= names.length; }
            catch (Exception e) { throw new AssertionError("IPC journal", e); }
        });
        List<String> events = call("read", 0);
        trace.append(events).append('\n');
        assertEquals(names.length, events.size());
        long previous = 0;
        for (int i = 0; i < names.length; i++) {
            String prefix = (i+1) + ":" + names[i] + ":N3-1:";
            assertTrue(events.get(i).startsWith(prefix));
            long time = Long.parseLong(events.get(i).substring(prefix.length()));
            assertTrue(time > previous);
            previous = time;
        }
    }

    private void quiet() throws Exception {
        List<String> start = call("read", 0);
        long end = SystemClock.elapsedRealtime() + 1000;
        do {
            TimeUnit.MILLISECONDS.sleep(100);
            assertEquals(start, call("read", 0));
        } while (SystemClock.elapsedRealtime() < end);
        trace.append("stable 1s\n");
    }

    private String title;

    private boolean trio(MediaMetadata m) {
        return m != null && title != null && title.equals(m.getString(METADATA_KEY_TITLE))
                && "N3".equals(m.getString(METADATA_KEY_ARTIST))
                && m.getLong(METADATA_KEY_DURATION) == 42000;
    }

    private void exercise() throws Exception {
        await("relay", () -> !sessions(APP).isEmpty());
        MediaController relay = unique(APP);
        assertNotNull(relay.getSessionToken());
        assertTrue(sessions(SIM).isEmpty());
        trace.append("01 shell access, unique relay, no simulator\n");
        relay.registerCallback(new MediaController.Callback() {
            @Override public void onMetadataChanged(MediaMetadata m) { metadataChanged = trio(m); }
        }, main);
        MediaController.TransportControls controls = relay.getTransportControls();
        controls.pause();
        await("cold launch", () -> !sessions(SIM).isEmpty());
        target = unique(SIM);
        check("play");
        quiet();
        trace.append("08 pause -> play\n");
        await("playing", () -> relay.getPlaybackState().getState() == STATE_PLAYING);
        int nonce = (int) SystemClock.elapsedRealtime();
        title = "Orbit" + nonce;
        call("metadata", nonce);
        await("trio", () -> metadataChanged && trio(relay.getMetadata()));
        trace.append("04 ").append(title).append(" N3 42000 callback + getter\n");
        assertTrue(call("clear", 0).isEmpty());
        call("manual", 0);
        controls.pause();
        check("pause");
        quiet();
        assertEquals(STATE_PLAYING, target.getPlaybackState().getState());
        call("confirm", STATE_PAUSED);
        await("paused", () -> relay.getPlaybackState().getState() == STATE_PAUSED);
        controls.play();
        check("pause", "play");
        call("confirm", STATE_PLAYING);
        await("resumed", () -> relay.getPlaybackState().getState() == STATE_PLAYING);
        controls.skipToNext();
        check("pause", "play", "next");
        controls.skipToPrevious();
        check("pause", "play", "next", "previous");
        quiet();
        trace.append("02 03 05 manual confirmed\n");
        call("add", 0);
        await("two", () -> sessions(SIM).size() == 2);
        List<MediaController> pair = sessions(SIM);
        assertEquals(2, pair.size());
        assertNotEquals(pair.get(0).getSessionToken(), pair.get(1).getSessionToken());
        controls.skipToNext();
        quiet();
        trace.append("06 two tokens, no extra callback\n");
        call("disable", 0);
        await("one", () -> sessions(SIM).size() == 1);
        assertEquals(target.getSessionToken(), unique(SIM).getSessionToken());
        target.registerCallback(new MediaController.Callback() {
            @Override public void onSessionDestroyed() { destroyed = true; }
        }, main);
        call("replace", 0);
        await("replacement", () -> destroyed && sessions(SIM).size() == 1
                && !target.getSessionToken().equals(unique(SIM).getSessionToken()));
        trace.append("07 destroyed + new token\n");
    }
}

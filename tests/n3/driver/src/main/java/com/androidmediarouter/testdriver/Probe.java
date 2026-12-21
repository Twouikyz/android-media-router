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
    private String scenario;
    private int exchanges;

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        scenario = args.getString("scenario", "Witness");
        start();
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        int code = 0;
        try {
            getUiAutomation().adoptShellPermissionIdentity("android.permission.MEDIA_CONTENT_CONTROL");
            exercise();
            trace.append("exchanges=").append(exchanges).append('\n');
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
        long sent = SystemClock.elapsedRealtimeNanos();
        target.sendCommand(name, args, new ResultReceiver(main) {
            @Override protected void onReceiveResult(int code, Bundle data) {
                if (code == 0) response.complete(data);
                else response.completeExceptionally(new IllegalArgumentException(name));
            }
        });
        Bundle data = response.get(3, TimeUnit.SECONDS);
        Log.i("N3IPC", scenario + " " + (++exchanges) + " " + name + " " + sent
                + " " + SystemClock.elapsedRealtimeNanos());
        String id = data.getString("stream");
        assertNotNull(id);
        if (stream == null) stream = id;
        assertEquals("journal lost", stream, id);
        assertEquals(generation, data.getString("generation"));
        List<String> events = data.getStringArrayList("events");
        assertNotNull(events);
        return events;
    }

    private String stream, generation = "N3-1";
    private List<String> accepted = Collections.emptyList();

    private long before(String action) throws Exception {
        if (target != null) {
            assertEquals("between phases", accepted, call("read", 0));
            trace.append(stream).append(' ').append(generation).append(" token=")
                    .append(target.getSessionToken()).append(" state=")
                    .append(target.getPlaybackState().getState());
        }
        long start = SystemClock.elapsedRealtimeNanos();
        trace.append(" J0=").append(accepted).append(" action=").append(action)
                .append(" start=").append(start).append('\n');
        return start;
    }

    private void observe(long start, String expected, long minimumMs, boolean replay) throws Exception {
        List<String> first = stream == null ? call("read", 0) : null;
        Journal journal = new Journal(stream, accepted, start, expected, generation, replay);
        long end = start + TimeUnit.MILLISECONDS.toNanos(minimumMs);
        long limit = end + TimeUnit.SECONDS.toNanos(32);
        while (true) {
            boolean elapsed = SystemClock.elapsedRealtimeNanos() >= end;
            List<String> events = first == null ? call("read", 0) : first;
            first = null;
            long now = SystemClock.elapsedRealtimeNanos();
            boolean last = elapsed && (expected == null || events.size() > accepted.size());
            Journal.Verdict verdict = journal.sample(stream, events, now, last || now >= limit);
            if (verdict != Journal.Verdict.WAIT) {
                trace.append(events).append(" at=").append(now).append(' ').append(verdict).append('\n');
                assertEquals(Journal.Verdict.OK, verdict);
                assertTrue("observation timeout", now < limit);
                accepted = events;
                return;
            }
            TimeUnit.MILLISECONDS.sleep(100);
        }
    }

    private void configure(String action, int value) throws Exception {
        long start = before(action);
        assertEquals(accepted, call(action, value));
        observe(start, null, 0, false);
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
        boolean play = "SC-01".equals(scenario);
        assertTrue(play || "SC-02".equals(scenario) || "Witness".equals(scenario));
        Log.i("N3Phase", scenario + " stimulus");
        long start = before(play ? "cold play" : "cold pause");
        if (play) controls.play();
        else controls.pause();
        await("cold launch", () -> !sessions(SIM).isEmpty());
        target = unique(SIM);
        observe(start, "play", 0, false);
        trace.append(scenario).append(" stream=").append(stream).append('\n');
        await("playing", () -> relay.getPlaybackState().getState() == STATE_PLAYING);
        if (!"Witness".equals(scenario)) {
            assertEquals(STATE_PLAYING, target.getPlaybackState().getState());
            // Cover the confirmation deadline from receipt plus one IPC budget.
            long received = Long.parseLong(accepted.get(0).split(":")[3]);
            observe(received, null, 23000, true);
            assertEquals(target.getSessionToken(), unique(SIM).getSessionToken());
            assertEquals(relay.getSessionToken(), unique(APP).getSessionToken());
            assertEquals(STATE_PLAYING, target.getPlaybackState().getState());
            assertEquals(STATE_PLAYING, relay.getPlaybackState().getState());
            return;
        }
        int nonce = (int) SystemClock.elapsedRealtime();
        title = "Orbit" + nonce;
        configure("metadata", nonce);
        await("trio", () -> metadataChanged && trio(relay.getMetadata()));
        trace.append("04 ").append(title).append(" N3 42000 callback + getter\n");
        configure("manual", 0);
        start = before("pause");
        controls.pause();
        observe(start, "pause", 0, false);
        assertEquals(STATE_PLAYING, target.getPlaybackState().getState());
        configure("confirm", STATE_PAUSED);
        await("paused", () -> relay.getPlaybackState().getState() == STATE_PAUSED);
        start = before("play");
        controls.play();
        observe(start, "play", 0, false);
        configure("confirm", STATE_PLAYING);
        await("resumed", () -> relay.getPlaybackState().getState() == STATE_PLAYING);
        start = before("next");
        controls.skipToNext();
        observe(start, "next", 0, false);
        start = before("previous");
        controls.skipToPrevious();
        observe(start, "previous", 0, false);
        trace.append("02 03 05 manual confirmed\n");
        configure("add", 0);
        await("two", () -> sessions(SIM).size() == 2);
        List<MediaController> pair = sessions(SIM);
        assertEquals(2, pair.size());
        assertNotEquals(pair.get(0).getSessionToken(), pair.get(1).getSessionToken());
        start = before("ambiguous next");
        controls.skipToNext();
        observe(start, null, 33000, false);
        trace.append("06 two tokens, no extra callback\n");
        configure("disable", 0);
        await("one", () -> sessions(SIM).size() == 1);
        assertEquals(target.getSessionToken(), unique(SIM).getSessionToken());
        target.registerCallback(new MediaController.Callback() {
            @Override public void onSessionDestroyed() { destroyed = true; }
        }, main);
        start = before("replace");
        assertEquals(accepted, call("replace", 0));
        await("replacement", () -> destroyed && sessions(SIM).size() == 1
                && !target.getSessionToken().equals(unique(SIM).getSessionToken()));
        target = unique(SIM);
        generation = "N3-3";
        observe(start, null, 33000, true);
        trace.append("07 destroyed + new token\n");
    }
}

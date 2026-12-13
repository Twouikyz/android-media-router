package com.androidmediarouter.app.infra;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import com.androidmediarouter.app.RelayApplication;
import com.androidmediarouter.app.application.MetadataTracker;
import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.SessionSnapshot;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import org.junit.runner.Description;
import org.junit.runner.OrderWith;
import org.junit.runner.manipulation.Ordering;
import java.util.List;
import org.junit.After;
import org.junit.Test;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import org.robolectric.shadows.ShadowMediaSessionManager;

@Config(sdk = 35)
@LooperMode(LooperMode.Mode.PAUSED)
@OrderWith(Robolectric053Test.ExperimentOrder.class)
@org.junit.runner.RunWith(RobolectricTestRunner.class)
public class Robolectric053Test {
    public static final class ExperimentOrder extends Ordering implements Ordering.Factory {
        @Override public Ordering create(Ordering.Context context) { return this; }

        @Override public List<Description> orderItems(Collection<Description> descriptions) {
            List<Description> ordered = new ArrayList<>(descriptions);
            Comparator<Description> byName = Comparator.comparing(Description::getDisplayName);
            ordered.sort(Boolean.getBoolean("media.router.reverseOrder") ? byName.reversed() : byName);
            return ordered;
        }
    }

    private final List<MediaSession> sessions = new ArrayList<>();

    private Context context() { return RuntimeEnvironment.getApplication(); }

    private ShadowMediaSessionManager manager() {
        return shadowOf(context().getSystemService(MediaSessionManager.class));
    }

    private MediaController controller(String packageName) {
        MediaSession session = new MediaSession(context(), "poc-" + sessions.size());
        sessions.add(session);
        MediaController controller = new MediaController(context(), session.getSessionToken());
        shadowOf(controller).setPackageName(packageName);
        return controller;
    }

    @After public void releaseSessions() {
        for (MediaSession session : sessions) session.release();
    }

    @Test public void frameworkAndProductResources() {
        assertEquals(35, Build.VERSION.SDK_INT);
        assertEquals("21", System.getProperty("java.specification.version"));
        assertTrue(context() instanceof RelayApplication);
        int label = context().getApplicationInfo().labelRes;
        assertNotEquals(0, label);
        assertEquals("Media Routeur", context().getString(label));
        System.out.println("API=" + Build.VERSION.SDK_INT + " JVM=" + System.getProperty("java.runtime.version"));
    }

    @Test public void productionStateConversion() {
        PlaybackState android = new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_PAUSE | PlaybackState.ACTION_SKIP_TO_NEXT)
                .setState(PlaybackState.STATE_PLAYING, 123, 1f, 456).build();
        com.androidmediarouter.app.model.PlaybackState state = AndroidPlayback.read(android);
        assertEquals(com.androidmediarouter.app.model.PlaybackState.Phase.PLAYING, state.phase);
        assertTrue(state.accepts(MediaCommand.PAUSE));
        assertTrue(state.accepts(MediaCommand.NEXT));
        assertFalse(state.accepts(MediaCommand.PREVIOUS));
        assertEquals(123, state.position);
        assertEquals(456, state.updatedAt);
        assertEquals(android.getActions(), AndroidPlayback.write(state).getActions());
        assertEquals(com.androidmediarouter.app.model.PlaybackState.Phase.UNKNOWN, AndroidPlayback.read(null).phase);
        PlaybackState transientState = new PlaybackState.Builder()
                .setActions(PlaybackState.ACTION_SKIP_TO_PREVIOUS)
                .setState(PlaybackState.STATE_BUFFERING, 0, 0f, 456).build();
        assertFalse(AndroidPlayback.read(transientState).accepts(MediaCommand.PREVIOUS));
        assertEquals(0, AndroidPlayback.write(AndroidPlayback.read(transientState)).getActions());
    }

    @Test public void sessionDiscoveryThroughBothProductionAdapters() {
        ShadowMediaSessionManager manager = manager();
        SpotifyAdapter adapter = new SpotifyAdapter(context());
        SpotifyMetadataSource metadata = new SpotifyMetadataSource(context(), new Handler(Looper.getMainLooper()));
        List<SessionSnapshot.Result> events = new ArrayList<SessionSnapshot.Result>();
        List<Boolean> metadataEvents = new ArrayList<Boolean>();
        assertEquals(SessionSnapshot.Result.ABSENT, adapter.snapshot().result);
        assertNull(metadata.uniqueSession());
        adapter.subscribe(() -> events.add(adapter.snapshot().result));
        Runnable unsubscribe = metadata.subscribe(() -> metadataEvents.add(metadata.uniqueSession() != null));

        manager.addController(controller("org.example.other"));
        MediaController first = controller("com.spotify.music");
        manager.addController(first);
        String originalToken = adapter.snapshot().token;
        assertEquals(first.getSessionToken(), metadata.uniqueSession().token());
        manager.addController(controller("com.spotify.music"));
        assertNull(metadata.uniqueSession());
        manager.clearControllers();
        MediaController replacement = controller("com.spotify.music");
        manager.addController(replacement);
        assertNotEquals(originalToken, adapter.snapshot().token);
        assertEquals(replacement.getSessionToken(), metadata.uniqueSession().token());
        assertEquals(Arrays.asList(SessionSnapshot.Result.ABSENT, SessionSnapshot.Result.UNIQUE,
                SessionSnapshot.Result.AMBIGUOUS, SessionSnapshot.Result.ABSENT,
                SessionSnapshot.Result.UNIQUE), events);
        assertEquals(Arrays.asList(false, true, false, false, true), metadataEvents);
        unsubscribe.run();
        adapter.unsubscribe();
        // Leave the last controller registered in the shadow to probe reset.
    }

    @Test public void commandsAndControlledCallbacks() {
        ShadowMediaSessionManager manager = manager();
        SpotifyAdapter adapter = new SpotifyAdapter(context());
        SpotifyMetadataSource source = new SpotifyMetadataSource(context(), new Handler(Looper.getMainLooper()));
        assertEquals(SessionSnapshot.Result.ABSENT, adapter.snapshot().result);
        MediaController controller = controller("com.spotify.music");
        org.robolectric.shadows.ShadowMediaController shadow = shadowOf(controller);
        org.robolectric.shadows.ShadowTransportControls transport = shadowOf(controller.getTransportControls());
        List<String> delivered = new ArrayList<String>();
        sessions.get(0).setCallback(new MediaSession.Callback() {
            @Override public void onPlay() { delivered.add("play"); }
            @Override public void onPause() { delivered.add("pause"); }
            @Override public void onSkipToNext() { delivered.add("next"); }
            @Override public void onSkipToPrevious() { delivered.add("previous"); }
        }, new Handler(Looper.getMainLooper()));
        manager.addController(controller);
        String token = adapter.snapshot().token;
        long[] actions = {PlaybackState.ACTION_PLAY, PlaybackState.ACTION_PAUSE,
                PlaybackState.ACTION_SKIP_TO_NEXT, PlaybackState.ACTION_SKIP_TO_PREVIOUS};
        MediaCommand[] commands = {MediaCommand.PLAY, MediaCommand.PAUSE, MediaCommand.NEXT, MediaCommand.PREVIOUS};
        for (int i = 0; i < commands.length; i++) {
            adapter.send(token, commands[i]);
            assertEquals(actions[i], transport.getLastPerformedAction());
            shadowOf(Looper.getMainLooper()).idle();
        }
        System.out.println("MediaSession.Callback deliveries after TransportControls: " + delivered);
        assertTrue(delivered.isEmpty());

        List<SessionSnapshot.Result> stateEvents = new ArrayList<SessionSnapshot.Result>();
        adapter.subscribe(() -> stateEvents.add(adapter.snapshot().result));
        adapter.observe(token);
        MediaController.Callback obsolete = shadow.getCallbacks().get(0);
        PlaybackState state = new PlaybackState.Builder()
                .setState(PlaybackState.STATE_PAUSED, 10, 0f, 50).build();
        shadow.setPlaybackState(state);
        shadow.executeOnPlaybackStateChanged(state);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(com.androidmediarouter.app.model.PlaybackState.Phase.PAUSED, adapter.activeState(token).phase);
        adapter.observe(null);
        obsolete.onPlaybackStateChanged(state);
        assertEquals(Arrays.asList(SessionSnapshot.Result.UNIQUE), stateEvents);
        adapter.observe(token);

        List<String> metadataEvents = new ArrayList<String>();
        MetadataTracker.Session session = source.uniqueSession();
        Runnable unsubscribe = session.subscribe(() -> metadataEvents.add(session.read().title),
                () -> metadataEvents.add("destroyed"));
        MediaMetadata metadata = new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, "track")
                .putString(MediaMetadata.METADATA_KEY_ARTIST, "artist")
                .putLong(MediaMetadata.METADATA_KEY_DURATION, 24000).build();
        shadow.setMetadata(metadata);
        shadow.executeOnMetadataChanged(metadata);
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(24000, session.read().durationMs.getAsLong());
        shadow.executeOnSessionDestroyed();
        shadowOf(Looper.getMainLooper()).idle();
        assertEquals(Arrays.asList("track", "destroyed"), metadataEvents);
        assertEquals(Arrays.asList(SessionSnapshot.Result.UNIQUE, SessionSnapshot.Result.ABSENT), stateEvents);
        unsubscribe.run();
        adapter.unsubscribe();
    }

    @Test public void schedulerUsesControlledClockAndCancellation() {
        AndroidScheduler scheduler = new AndroidScheduler();
        org.robolectric.shadows.ShadowLooper looper = shadowOf(Looper.getMainLooper());
        List<String> delivered = new ArrayList<String>();
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(() -> delivered.add("now"));
        scheduler.after(10, () -> delivered.add("first"));
        scheduler.after(10, () -> delivered.add("second"));
        scheduler.after(5, () -> delivered.add("cancelled")).run();
        assertTrue(delivered.isEmpty());
        looper.idle();
        assertEquals(Arrays.asList("now"), delivered);
        looper.idleFor(Duration.ofMillis(9));
        assertEquals(Arrays.asList("now"), delivered);
        looper.idleFor(Duration.ofMillis(1));
        assertEquals(Arrays.asList("now", "first", "second"), delivered);
    }
}

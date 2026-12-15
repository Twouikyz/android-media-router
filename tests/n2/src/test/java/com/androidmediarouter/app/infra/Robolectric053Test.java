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
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import com.androidmediarouter.app.application.Ports;
import com.androidmediarouter.app.application.RelayService;
import com.androidmediarouter.app.exposition.MainActivity;
import com.androidmediarouter.app.model.TrackMetadata;
import java.util.function.Consumer;
import org.robolectric.Robolectric;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.robolectric.shadow.api.Shadow;
import org.robolectric.shadows.ShadowLog;
import org.robolectric.shadows.ShadowLooper;
import org.robolectric.shadows.ShadowMediaSession;
import org.robolectric.shadows.ShadowSettings;
import org.robolectric.util.ReflectionHelpers;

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

    @Test public void changingCapabilitiesAndReplacementDetachOldController() {
        SpotifyAdapter commands = new SpotifyAdapter(context());
        SpotifyMetadataSource tracks = new SpotifyMetadataSource(context(), new Handler(Looper.getMainLooper()));
        MediaController a = controller("com.spotify.music");
        MediaController b = controller("com.spotify.music");
        manager().addController(controller("org.example.other"));
        manager().addController(a);
        String token = commands.snapshot().token;
        assertEquals(a.getSessionToken(), tracks.uniqueSession().token());
        List<SessionSnapshot.Result> events = new ArrayList<>();
        commands.subscribe(() -> events.add(commands.snapshot().result));
        try {
            commands.observe(token);
            MediaController.Callback old = shadowOf(a).getCallbacks().get(0);
            for (int phase : new int[] { PlaybackState.STATE_CONNECTING, PlaybackState.STATE_BUFFERING,
                    PlaybackState.STATE_PAUSED, PlaybackState.STATE_PLAYING }) {
                for (long mask : new long[] { 0, PlaybackState.ACTION_SKIP_TO_NEXT,
                        PlaybackState.ACTION_SKIP_TO_PREVIOUS,
                        PlaybackState.ACTION_SKIP_TO_NEXT | PlaybackState.ACTION_SKIP_TO_PREVIOUS }) {
                    PlaybackState state = new PlaybackState.Builder().setState(phase, 1, 1, 10)
                            .setActions(mask).build();
                    shadowOf(a).setPlaybackState(state);
                    shadowOf(a).executeOnPlaybackStateChanged(state);
                    shadowOf(Looper.getMainLooper()).idle();
                    long expected = phase == PlaybackState.STATE_PAUSED || phase == PlaybackState.STATE_PLAYING
                            ? mask : 0;
                    assertEquals(expected, AndroidPlayback.write(commands.activeState(token)).getActions());
                }
            }
            assertEquals(java.util.Collections.nCopies(16, SessionSnapshot.Result.UNIQUE), events);
            events.clear();
            manager().addController(b);
            assertNull(tracks.uniqueSession());
            commands.observe(null);
            manager().clearControllers();
            manager().addController(b);
            String replacement = commands.snapshot().token;
            assertNotEquals(token, replacement);
            assertEquals(b.getSessionToken(), tracks.uniqueSession().token());
            commands.observe(replacement);
            old.onSessionDestroyed();
            old.onPlaybackStateChanged(null);
            shadowOf(Looper.getMainLooper()).idle();
            assertEquals(Arrays.asList(SessionSnapshot.Result.AMBIGUOUS, SessionSnapshot.Result.ABSENT,
                    SessionSnapshot.Result.UNIQUE), events);
            assertEquals(replacement, commands.snapshot().token);
        } finally {
            commands.unsubscribe();
            manager().clearControllers();
        }
    }

    @Test public void cancellationAtBoundaryLeavesNoLateTask() {
        AndroidScheduler scheduler = new AndroidScheduler();
        ShadowLooper clock = shadowOf(Looper.getMainLooper());
        List<String> events = new ArrayList<>();
        Runnable cancel = scheduler.after(30, () -> events.add("old"));
        clock.idleFor(Duration.ofMillis(29));
        assertTrue(events.isEmpty());
        cancel.run();
        scheduler.after(1, () -> events.add("new"));
        clock.idleFor(Duration.ofMillis(1));
        assertEquals(Arrays.asList("new"), events);
        clock.idleFor(Duration.ofMillis(30));
        assertEquals(Arrays.asList("new"), events);
    }

    // Capture arguments at the public API boundary. No simulated delivery to a client.
    @Implements(MediaSession.class)
    public static class RecordingSession extends ShadowMediaSession {
        MediaMetadata metadata;
        PlaybackState playback;
        int writes;

        @Implementation protected void setMetadata(MediaMetadata value) {
            metadata = value;
            writes++;
        }

        @Implementation protected void setPlaybackState(PlaybackState value) {
            playback = value;
        }
    }

    @Test @Config(shadows = RecordingSession.class)
    public void publicTrioReplacesFallbackWithoutChangingPlayback() {
        MediaController target = controller("com.spotify.music");
        manager().addController(target);
        SpotifyMetadataSource source = new SpotifyMetadataSource(context(), new Handler(Looper.getMainLooper()));
        MetadataTracker.Session input = source.uniqueSession();
        assertNull(input.read());
        List<MediaSession> created = new ArrayList<>();
        FallbackSession relay = new FallbackSession(context(), session -> {
            created.add(session);
            return new MediaSession.Callback() {};
        }, ignored -> {});
        relay.activate();
        try {
            RecordingSession out = Shadow.extract(created.get(0));
            String titleKey = MediaMetadata.METADATA_KEY_TITLE;
            String artistKey = MediaMetadata.METADATA_KEY_ARTIST;
            String durationKey = MediaMetadata.METADATA_KEY_DURATION;
            assertEquals("Media Routeur", out.metadata.getString(titleKey));
            assertNull(out.metadata.getString(artistKey));
            assertFalse(out.metadata.containsKey(durationKey));
            PlaybackState initial = out.playback;
            assertEquals(PlaybackState.STATE_PAUSED, initial.getState());
            for (String title : new String[] { null, " ", "Private title" }) {
                for (String artist : new String[] { null, "\t", "Private artist" }) {
                    for (Long duration : new Long[] { null, 245678L, 0L, 1L, -1L }) {
                        MediaMetadata.Builder data = new MediaMetadata.Builder();
                        if (title != null) data.putString(titleKey, title);
                        if (artist != null) data.putString(artistKey, artist);
                        if (duration != null) data.putLong(durationKey, duration);
                        shadowOf(target).setMetadata(data.build());
                        int before = out.writes;
                        relay.publishMetadata(input.read());
                        assertEquals(before + 1, out.writes);
                        assertEquals("Private title".equals(title) ? title : "Titre inconnu",
                                out.metadata.getString(titleKey));
                        assertEquals("Private artist".equals(artist) ? artist : "Artiste inconnu",
                                out.metadata.getString(artistKey));
                        assertEquals(duration != null && duration > 0, out.metadata.containsKey(durationKey));
                        if (duration != null && duration > 0)
                            assertEquals(duration.longValue(), out.metadata.getLong(durationKey));
                        assertSame(initial, out.playback);
                    }
                }
            }
        } finally {
            relay.release();
            manager().clearControllers();
        }
    }

    @Test @Config(shadows = RecordingSession.class)
    public void metadataLifecycleFailureLogsNoPayloadAndAllowsRelease() {
        ShadowLog.clear();
        List<MediaSession> created = new ArrayList<>();
        FallbackSession relay = new FallbackSession(context(), session -> {
            created.add(session);
            return new MediaSession.Callback() {};
        }, enabled -> {
            if (enabled) throw new IllegalStateException("private-title private-artist 987654");
        });
        relay.activate();
        try {
            assertTrue(relay.owns(created.get(0)));
            relay.publishMetadata(new TrackMetadata("private-title", "private-artist", 987654));
            RecordingSession out = Shadow.extract(created.get(0));
            assertEquals("private-title", out.metadata.getString(MediaMetadata.METADATA_KEY_TITLE));
            boolean warned = false;
            for (ShadowLog.LogItem item : ShadowLog.getLogsForTag("MediaRouter")) {
                warned |= item.msg.contains("suivi des métadonnées");
                assertNull(item.throwable);
                for (String secret : new String[] { "private-title", "private-artist", "987654" })
                    assertFalse(item.msg.contains(secret));
            }
            assertTrue(warned);
        } finally {
            relay.release();
        }
        assertFalse(relay.owns(created.get(0)));
    }

    private static final class MemoryActivation implements Ports.ActivationStorePort {
        boolean on;
        @Override public void load(Consumer<Boolean> loaded) { loaded.accept(on); }
        @Override public void write(boolean value, Consumer<Boolean> saved) {
            on = value;
            saved.accept(true);
        }
    }

    private void grantNotifications(boolean granted) {
        shadowOf(context().getSystemService(NotificationManager.class))
                .setNotificationListenerAccessGranted(new ComponentName(context(), SessionAccessService.class), granted);
    }

    private void installSpotify() {
        PackageInfo info = new PackageInfo();
        info.packageName = "com.spotify.music";
        shadowOf(context().getPackageManager()).installPackage(info);
    }

    private static void checkMenu(MainActivity activity, boolean on, int color, String label, String reason) {
        Switch toggle = ReflectionHelpers.getField(activity, "enabled");
        TextView status = ReflectionHelpers.getField(activity, "status");
        assertEquals(on, toggle.isChecked());
        assertTrue(toggle.isEnabled());
        assertEquals(color, toggle.getThumbTintList().getDefaultColor());
        assertEquals(color, status.getCurrentTextColor());
        assertTrue(status.getText().toString(), status.getText().toString().startsWith(label + " · "));
        assertTrue(status.getText().toString(), status.getText().toString().contains(reason));
    }

    private static void normal(MainActivity activity) {
        checkMenu(activity, true, Color.rgb(27, 105, 57), "Normal", "Relais opérationnel");
    }

    @Test public void menuRefreshesOnReturnFromSettingsAndDetachesOldView() {
        RelayApplication app = (RelayApplication) context();
        RelayService original = app.relay();
        installSpotify();
        grantNotifications(true);
        ShadowSettings.setCanDrawOverlays(true);
        // Keep disk I/O out of the Activity lifecycle under test.
        RelayService service = new RelayService(new AndroidEnvironment(app), new MemoryActivation(),
                new FallbackSession(app, session -> new MediaSession.Callback() {}, ignored -> {}),
                new SpotifyAdapter(app), new AndroidScheduler(), 30_000, 20_000, ignored -> {});
        ReflectionHelpers.setField(app, "relay", service);
        service.connectionChanged(true);
        ActivityController<MainActivity> screen = Robolectric.buildActivity(MainActivity.class).setup();
        try {
            MainActivity activity = screen.get();
            checkMenu(activity, false, Color.DKGRAY, "Désactivé", "Relais désactivé");
            Switch toggle = ReflectionHelpers.getField(activity, "enabled");
            toggle.performClick();
            normal(activity);
            service.connectionChanged(false);
            checkMenu(activity, true, Color.rgb(154, 77, 0), "Indisponible", "déconnecté");
            service.connectionChanged(true);
            normal(activity);
            for (boolean notifications : new boolean[] { true, false }) {
                if (notifications) grantNotifications(false);
                else ShadowSettings.setCanDrawOverlays(false);
                screen.pause().resume();
                checkMenu(activity, true, Color.rgb(168, 34, 34), "Erreur",
                        notifications ? "notifications" : "superposition");
                Button button = ReflectionHelpers.getField(activity,
                        notifications ? "notificationSettings" : "overlaySettings");
                assertEquals(View.VISIBLE, button.getVisibility());
                button.performClick();
                assertEquals(notifications ? Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
                                : Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        shadowOf(activity).getNextStartedActivity().getAction());
                screen.pause();
                if (notifications) grantNotifications(true);
                else ShadowSettings.setCanDrawOverlays(true);
                screen.resume();
                normal(activity);
                assertEquals(View.GONE, button.getVisibility());
            }
            shadowOf(app.getPackageManager()).removePackage("com.spotify.music");
            screen.pause().resume();
            checkMenu(activity, true, Color.rgb(168, 34, 34), "Erreur", "Spotify est absent");
            screen.recreate();
            assertNotSame(activity, screen.get());
            installSpotify();
            screen.pause().resume();
            normal(screen.get());
            checkMenu(activity, true, Color.rgb(168, 34, 34), "Erreur", "Spotify est absent");
        } finally {
            screen.pause().stop().destroy();
            service.connectionChanged(false);
            ReflectionHelpers.setField(app, "relay", original);
            grantNotifications(false);
            ShadowSettings.setCanDrawOverlays(false);
            shadowOf(app.getPackageManager()).removePackage("com.spotify.music");
        }
    }
}

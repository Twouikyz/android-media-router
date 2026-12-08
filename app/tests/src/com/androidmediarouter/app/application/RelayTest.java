package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.FailureReason;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.PlaybackState.Phase;
import com.androidmediarouter.app.model.RelayState;
import com.androidmediarouter.app.model.SessionSnapshot;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import static org.junit.jupiter.api.Assertions.*;

final class RelayTest {
    private static PlaybackState state(Phase phase) {
        return new PlaybackState(phase, true, true, -1, 0, 0);
    }

    private static final class Fixture implements Ports.SpotifyPort, Ports.SchedulerPort,
            Ports.FallbackSessionPort, Ports.EnvironmentPort, Ports.ActivationStorePort {
        SessionSnapshot snapshot = SessionSnapshot.of(SessionSnapshot.Result.ABSENT);
        final List<String> commands = new ArrayList<>();
        final List<FailureReason> results = new ArrayList<>();
        PlaybackState published;
        Runnable listener;
        Runnable timer;
        long delay;
        int launches;
        int activations;
        int releases;
        boolean installed = true;
        boolean notifications = true;
        boolean overlay = true;
        Boolean persisted;
        Boolean requested;
        Consumer<Boolean> save;
        RelayState view;

        PlaybackRelay playback() {
            return new PlaybackRelay(this, this, 30_000, 20_000, this::publish, results::add, ignored -> {});
        }

        RelayService service() {
            RelayService relay = new RelayService(this, this, this, this, this, 30_000, 20_000, ignored -> {});
            relay.observe(state -> view = state);
            return relay;
        }

        void session(String token, Phase phase) {
            snapshot = SessionSnapshot.unique(token, state(phase));
            if (listener != null) listener.run();
        }

        void save(boolean success) {
            if (success) persisted = requested;
            save.accept(success);
        }

        @Override public void subscribe(Runnable changed) { listener = changed; }

        @Override public SessionSnapshot snapshot() {
            assertNotNull(listener, "Le listener précède la lecture initiale");
            return snapshot;
        }

        @Override public PlaybackState activeState(String token) {
            return token.equals(snapshot.token) ? snapshot.state : null;
        }

        @Override public void observe(String token) {}
        @Override public void unsubscribe() { listener = null; }
        @Override public boolean launch() { launches++; return true; }
        @Override public void send(String token, MediaCommand command) { commands.add(token + ":" + command); }
        @Override public Runnable after(long milliseconds, Runnable task) {
            timer = task;
            delay = milliseconds;
            return () -> { if (timer == task) timer = null; };
        }

        @Override public void activate() { activations++; publish(PlaybackState.FALLBACK); }
        @Override public void publish(PlaybackState state) { published = state; }
        @Override public void release() { releases++; }
        @Override public boolean spotifyInstalled() { return installed; }
        @Override public boolean notificationsGranted() { return notifications; }
        @Override public boolean overlayGranted() { return overlay; }
        @Override public void load(Consumer<Boolean> loaded) { loaded.accept(persisted); }
        @Override public void write(boolean value, Consumer<Boolean> saved) { requested = value; save = saved; }
    }

    @Test void confirmedAbsenceConvertsPauseAndOnlySendsOnePlay() {
        Fixture f = new Fixture();
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PAUSE);
        assertEquals(1, f.launches);
        assertEquals(30_000, f.delay);
        f.session("a", Phase.CONNECTING);
        assertTrue(f.commands.isEmpty());
        f.session("a", Phase.PAUSED);
        assertEquals(20_000, f.delay);
        assertEquals(java.util.Collections.singletonList("a:PLAY"), f.commands);
        assertEquals(Phase.PAUSED, f.published.phase);
        f.session("a", Phase.PLAYING);
        assertEquals(Phase.PLAYING, f.published.phase);
        assertNull(f.timer);
        assertNull(f.results.get(0));
    }

    @Test void failedOrAmbiguousReadCannotStartSpotify() {
        for (SessionSnapshot.Result result : new SessionSnapshot.Result[] {
                SessionSnapshot.Result.FAILED, SessionSnapshot.Result.AMBIGUOUS }) {
            Fixture f = new Fixture();
            f.snapshot = SessionSnapshot.of(result);
            f.playback().request(MediaCommand.PAUSE);
            assertEquals(0, f.launches);
            assertTrue(f.commands.isEmpty());
            assertNotNull(f.results.get(0));
            assertNull(f.timer);
        }
    }

    @Test void transientPauseRetainsMeaningAndDoesNotLaunch() {
        Fixture f = new Fixture();
        f.session("a", Phase.BUFFERING);
        f.playback().request(MediaCommand.PAUSE);
        assertEquals(0, f.launches);
        assertTrue(f.commands.isEmpty());
        f.session("a", Phase.PLAYING);
        assertEquals(java.util.Collections.singletonList("a:PAUSE"), f.commands);
        f.session("a", Phase.PAUSED);
        assertNull(f.results.get(0));
    }

    @Test void transientPlayWaitsWithoutLaunchingAgain() {
        Fixture f = new Fixture();
        f.session("a", Phase.CONNECTING);
        f.playback().request(MediaCommand.PLAY);
        assertEquals(0, f.launches);
        f.session("a", Phase.PAUSED);
        assertEquals(java.util.Collections.singletonList("a:PLAY"), f.commands);
    }

    @Test void concurrentIgnoredThenSuccessiveAcceptedAndNativeUpdateOnlyPublishes() {
        Fixture f = new Fixture();
        f.session("a", Phase.PAUSED);
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PLAY);
        relay.request(MediaCommand.PAUSE);
        f.session("a", Phase.PLAYING);
        f.session("a", Phase.PAUSED);
        assertEquals(Phase.PAUSED, f.published.phase);
        assertEquals(1, f.commands.size());
        relay.request(MediaCommand.PAUSE);
        assertEquals(java.util.Arrays.asList("a:PLAY", "a:PAUSE"), f.commands);
        assertNull(f.timer);
    }

    @Test void availabilityAndConfirmationExpiryAllowNewAttempts() {
        Fixture f = new Fixture();
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PLAY);
        f.timer.run();
        assertNotNull(f.results.get(0));
        f.session("a", Phase.PAUSED);
        relay.request(MediaCommand.PLAY);
        f.timer.run();
        assertNotNull(f.results.get(1));
        relay.request(MediaCommand.PLAY);
        assertEquals(2, f.commands.size());
    }

    @Test void replacementDoesNotRetargetAndFallbackReturns() {
        Fixture f = new Fixture();
        f.session("a", Phase.CONNECTING);
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PAUSE);
        f.session("b", Phase.PLAYING);
        assertEquals(PlaybackState.FALLBACK, f.published);
        assertTrue(f.commands.isEmpty());
        assertNotNull(f.results.get(0));
        relay.request(MediaCommand.PAUSE);
        assertEquals(java.util.Collections.singletonList("b:PAUSE"), f.commands);
    }

    @Test void stopCancelsAndLateCallbacksCannotReplay() {
        Fixture f = new Fixture();
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PLAY);
        Runnable lateListener = f.listener;
        Runnable lateTimer = f.timer;
        relay.stop();
        f.session("a", Phase.PAUSED);
        lateListener.run();
        lateTimer.run();
        assertTrue(f.commands.isEmpty());
        assertTrue(f.results.isEmpty());
    }

    @Test void configurationChecksReadinessAndWaitsForDurableOn() {
        Fixture f = new Fixture();
        RelayService relay = f.service();
        relay.configure();
        assertNull(f.save);
        relay.connectionChanged(true);
        assertNull(f.view.intention);
        relay.configure();
        assertTrue(f.view.saving);
        assertEquals(0, f.activations);
        f.save(true);
        assertEquals(Boolean.TRUE, f.view.intention);
        assertEquals(RelayState.Status.NORMAL, f.view.status);
        assertEquals(1, f.activations);
        assertEquals(0, f.launches);
    }

    @Test void failedWriteKeepsPreviousIntentionAndOffBlocksPendingCommand() {
        Fixture f = new Fixture();
        f.persisted = true;
        RelayService relay = f.service();
        relay.connectionChanged(true);
        relay.setEnabled(false);
        relay.command(MediaCommand.PLAY);
        assertEquals(0, f.launches);
        assertEquals(1, f.releases);
        f.save(false);
        assertEquals(Boolean.TRUE, f.view.intention);
        assertTrue(f.view.reason.contains("enregistrer"));
    }

    @Test void persistedOffStaysOffAcrossReconnectAndStatesReflectPrerequisites() {
        Fixture f = new Fixture();
        f.persisted = false;
        RelayService relay = f.service();
        relay.connectionChanged(true);
        assertEquals(RelayState.Status.DISABLED, f.view.status);
        assertEquals(0, f.activations);
        f.overlay = false;
        relay.setEnabled(true);
        f.save(true);
        assertEquals(RelayState.Status.ERROR, f.view.status);
        assertEquals(Boolean.TRUE, f.view.intention);
        f.overlay = true;
        relay.refresh();
        assertEquals(RelayState.Status.NORMAL, f.view.status);
        relay.connectionChanged(false);
        assertEquals(RelayState.Status.UNAVAILABLE, f.view.status);
        assertEquals(1, f.releases);
        assertEquals(0, f.launches);
    }

    @Test void commandFailureRetainsOnAndLaterObservedSuccessRestoresNormal() {
        Fixture f = new Fixture();
        f.persisted = true;
        RelayService relay = f.service();
        relay.connectionChanged(true);
        f.snapshot = SessionSnapshot.of(SessionSnapshot.Result.FAILED);
        relay.command(MediaCommand.PAUSE);
        assertEquals(RelayState.Status.ERROR, f.view.status);
        assertEquals(Boolean.TRUE, f.view.intention);
        relay.refresh();
        assertEquals(RelayState.Status.ERROR, f.view.status);
        f.session("a", Phase.PAUSED);
        relay.command(MediaCommand.PLAY);
        f.session("a", Phase.PLAYING);
        assertEquals(RelayState.Status.NORMAL, f.view.status);
        assertEquals(java.util.Collections.singletonList("a:PLAY"), f.commands);
        assertEquals(0, f.launches);
    }
}

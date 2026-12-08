package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.FailureReason;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.PlaybackState.Phase;
import com.androidmediarouter.app.model.RelayState;
import com.androidmediarouter.app.model.SessionSnapshot;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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
        boolean sendFails;
        Runnable duringSend = () -> {};
        String observed;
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
            session(token, state(phase));
        }

        void session(String token, PlaybackState playback) {
            snapshot = SessionSnapshot.unique(token, playback);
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

        @Override public void observe(String token) { observed = token; }
        @Override public void unsubscribe() { listener = null; observe(null); }
        @Override public boolean launch() { launches++; return true; }
        @Override public void send(String token, MediaCommand command) {
            commands.add(token + ":" + command);
            duringSend.run();
            if (sendFails) throw new IllegalStateException("Envoi refusé");
        }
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

    private static PlaybackState withSkipActions(Phase phase, boolean next, boolean previous) {
        return new PlaybackState(phase, true, true, next, previous, 250, 1, 50);
    }

    @Test void eachSkipSendsOnceInPlayAndPauseAndEndsWithoutConfirmation() {
        for (Phase phase : new Phase[] { Phase.PLAYING, Phase.PAUSED }) {
            Fixture f = new Fixture();
            f.session("a", withSkipActions(phase, true, true));
            PlaybackRelay relay = f.playback();
            relay.request(MediaCommand.PREVIOUS);
            assertNull(f.timer);
            assertNull(f.listener);
            assertNull(f.published);
            relay.request(MediaCommand.NEXT);
            assertEquals(Arrays.asList("a:PREVIOUS", "a:NEXT"), f.commands);
            assertNull(f.timer);
            assertTrue(f.results.isEmpty(), "L’envoi n’est pas une confirmation");
            assertEquals(0, f.launches);
        }
    }

    @Test void eachSkipIgnoresAbsenceAndChecksItsOwnActionFlag() {
        for (MediaCommand command : new MediaCommand[] { MediaCommand.NEXT, MediaCommand.PREVIOUS }) {
            Fixture f = new Fixture();
            PlaybackRelay relay = f.playback();
            relay.request(command);
            f.session("a", withSkipActions(Phase.PAUSED,
                    command == MediaCommand.PREVIOUS, command == MediaCommand.NEXT));
            relay.request(command);
            assertTrue(f.commands.isEmpty());
            assertEquals(0, f.launches);
            assertNull(f.timer);
            assertNull(f.listener);
            assertTrue(f.results.isEmpty());
        }
    }

    @Test void skipAmbiguityAndAccessFailureFailWithoutLaunchOrSend() {
        for (SessionSnapshot.Result outcome : new SessionSnapshot.Result[] {
                SessionSnapshot.Result.AMBIGUOUS, SessionSnapshot.Result.FAILED }) {
            Fixture f = new Fixture();
            f.snapshot = SessionSnapshot.of(outcome);
            f.playback().request(MediaCommand.NEXT);
            assertEquals(Collections.singletonList(outcome == SessionSnapshot.Result.AMBIGUOUS
                    ? FailureReason.AMBIGUOUS : FailureReason.ACCESS), f.results);
            assertTrue(f.commands.isEmpty());
            assertEquals(0, f.launches);
            assertNull(f.timer);
        }
    }

    @Test void skipWaitsForTransientSessionButTimesOutOrRejectsReplacement() {
        for (boolean replacement : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.session("a", withSkipActions(Phase.CONNECTING, true, true));
            f.playback().request(MediaCommand.PREVIOUS);
            assertEquals("a", f.observed);
            assertEquals(30_000, f.delay);
            if (replacement) f.session("b", withSkipActions(Phase.PAUSED, true, true));
            else f.timer.run();
            assertEquals(Collections.singletonList(replacement ? FailureReason.LOST
                    : FailureReason.SESSION_TIMEOUT), f.results);
            assertTrue(f.commands.isEmpty());
            assertNull(f.timer);
            assertNull(f.observed);
            assertEquals(0, f.launches);
        }
    }

    @Test void allSixteenConcurrentPairsAreIgnoredDuringAvailability() {
        for (MediaCommand first : MediaCommand.values()) {
            for (MediaCommand concurrent : MediaCommand.values()) {
                Fixture f = new Fixture();
                f.session("a", withSkipActions(Phase.CONNECTING, true, true));
                PlaybackRelay relay = f.playback();
                relay.request(first);
                Runnable originalDeadline = f.timer;
                relay.request(concurrent);
                assertSame(originalDeadline, f.timer, first + " / " + concurrent);
                f.session("a", withSkipActions(Phase.PAUSED, true, true));
                f.session("a", withSkipActions(Phase.PLAYING, true, true));
                assertEquals(Collections.singletonList("a:" + first), f.commands);
                assertNull(f.timer);
                assertEquals(0, f.launches);
            }
        }
    }

    @Test void skipsDoNotInterruptPlayOrPauseConfirmation() {
        for (MediaCommand first : new MediaCommand[] { MediaCommand.PLAY, MediaCommand.PAUSE }) {
            Fixture f = new Fixture();
            f.session("a", withSkipActions(first == MediaCommand.PLAY ? Phase.PAUSED : Phase.PLAYING, true, true));
            PlaybackRelay relay = f.playback();
            relay.request(first);
            Runnable confirmation = f.timer;
            assertEquals(20_000, f.delay);
            relay.request(MediaCommand.NEXT);
            relay.request(MediaCommand.PREVIOUS);
            assertSame(confirmation, f.timer);
            f.session("a", withSkipActions(first == MediaCommand.PLAY ? Phase.PLAYING : Phase.PAUSED, true, true));
            assertEquals(Collections.singletonList("a:" + first), f.commands);
            assertEquals(1, f.results.size());
            assertNull(f.results.get(0));
        }
    }

    @Test void skipKeepsExistingAssociationEvenOnSendError() {
        Fixture f = new Fixture();
        f.session("a", withSkipActions(Phase.PLAYING, true, false));
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PLAY);
        Runnable listener = f.listener;
        assertTrue(f.published.next);
        assertFalse(f.published.previous);
        f.sendFails = true;
        relay.request(MediaCommand.NEXT);
        assertEquals(FailureReason.SEND, f.results.get(1));
        assertSame(listener, f.listener);
        assertEquals("a", f.observed);
        f.session("a", withSkipActions(Phase.PAUSED, false, true));
        assertEquals(Phase.PAUSED, f.published.phase);
        assertFalse(f.published.next);
        assertTrue(f.published.previous);
        assertEquals(Arrays.asList("a:PLAY", "a:NEXT"), f.commands);
        assertNull(f.timer);
    }

    @Test void offCancelsSkipAndRejectsLateEvents() {
        Fixture f = new Fixture();
        f.persisted = true;
        RelayService relay = f.service();
        relay.connectionChanged(true);
        f.session("a", withSkipActions(Phase.CONNECTING, true, true));
        relay.command(MediaCommand.NEXT);
        Runnable lateListener = f.listener;
        Runnable lateTimer = f.timer;
        relay.setEnabled(false);
        f.save(true);
        relay.command(MediaCommand.PREVIOUS);
        f.session("a", withSkipActions(Phase.PLAYING, true, true));
        lateListener.run();
        lateTimer.run();
        assertTrue(f.commands.isEmpty());
        assertEquals(0, f.launches);
        assertFalse(PlaybackState.FALLBACK.next);
        assertFalse(PlaybackState.FALLBACK.previous);
    }

    @Test void commandDuringSkipSendIsNotQueuedAndLaterPlayCanProceed() {
        Fixture f = new Fixture();
        f.session("a", withSkipActions(Phase.PAUSED, true, true));
        PlaybackRelay relay = f.playback();
        f.duringSend = () -> relay.request(MediaCommand.PLAY);
        relay.request(MediaCommand.NEXT);
        assertEquals(Collections.singletonList("a:NEXT"), f.commands);
        assertNull(f.timer);
        f.duringSend = () -> {};
        relay.request(MediaCommand.PLAY);
        assertEquals(Arrays.asList("a:NEXT", "a:PLAY"), f.commands);
        assertEquals(20_000, f.delay);
    }
}

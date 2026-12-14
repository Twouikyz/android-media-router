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
        long now;
        long deadline;
        boolean launchAccepted = true;
        boolean activationFails;
        boolean deferLoad;
        Consumer<Boolean> pendingLoad;
        PlaybackState stillActiveA;
        final List<Phase> publications = new ArrayList<>();
        int launches;
        int activations;
        int releases;
        boolean installed = true;
        boolean notifications = true;
        boolean overlay = true;
        boolean sendFails;
        Runnable duringSend = () -> {};
        Runnable onObserve = () -> {};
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
            if (token.equals(snapshot.token)) return snapshot.state;
            return "a".equals(token) ? stillActiveA : null;
        }

        @Override public void observe(String token) {
            observed = token;
            if (token != null) onObserve.run();
        }
        @Override public void unsubscribe() { listener = null; observe(null); }
        @Override public boolean launch() { launches++; return launchAccepted; }
        @Override public void send(String token, MediaCommand command) {
            commands.add(token + ":" + command);
            duringSend.run();
            if (sendFails) throw new IllegalStateException("Envoi refusé");
        }
        @Override public Runnable after(long milliseconds, Runnable task) {
            assertNull(timer, "Previous deadline must be cancelled before rearming");
            deadline = now + milliseconds;
            timer = task;
            delay = milliseconds;
            return () -> { if (timer == task) timer = null; };
        }

        @Override public void activate() {
            if (activationFails) throw new IllegalStateException("activation refused");
            activations++;
            publish(PlaybackState.FALLBACK);
        }
        @Override public void publish(PlaybackState state) {
            published = state;
            publications.add(state.phase);
        }

        void advance(long milliseconds) {
            long end = now + milliseconds;
            if (timer != null && deadline <= end) {
                now = deadline;
                Runnable due = timer;
                timer = null;
                due.run();
            }
            now = end;
        }
        @Override public void release() { releases++; }
        @Override public boolean spotifyInstalled() { return installed; }
        @Override public boolean notificationsGranted() { return notifications; }
        @Override public boolean overlayGranted() { return overlay; }
        @Override public void load(Consumer<Boolean> loaded) {
            if (deferLoad) pendingLoad = loaded;
            else loaded.accept(persisted);
        }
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

    private static final MediaCommand[] TRANSPORT = { MediaCommand.PLAY, MediaCommand.PAUSE };
    private static final MediaCommand[] SKIPS = { MediaCommand.NEXT, MediaCommand.PREVIOUS };

    @Test void coldPlayWaitsForFirstUsableSessionAndNeverReplays() {
        Fixture f = new Fixture();
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PLAY);
        f.listener.run();
        f.session("a", Phase.CONNECTING);
        f.advance(29_999);
        assertTrue(f.commands.isEmpty());
        assertTrue(f.results.isEmpty());
        f.session("a", Phase.PAUSED);
        assertEquals(1, f.launches);
        assertEquals(49_999, f.deadline);
        assertEquals(Phase.PAUSED, f.published.phase);
        f.advance(19_999);
        assertTrue(f.results.isEmpty());
        f.session("a", Phase.PLAYING);
        f.advance(2);
        f.session("a", Phase.PAUSED);
        assertEquals(Phase.PAUSED, f.published.phase);
        assertEquals(Collections.singletonList("a:PLAY"), f.commands);
        assertEquals(Collections.singletonList(null), f.results);
        assertNull(f.timer);
    }

    @Test void refusedLaunchEndsImmediatelyWithoutImplicitRetry() {
        for (MediaCommand command : TRANSPORT) {
            Fixture f = new Fixture();
            f.launchAccepted = false;
            PlaybackRelay relay = f.playback();
            relay.request(command);
            assertEquals(Collections.singletonList(FailureReason.LAUNCH), f.results);
            assertNull(f.timer);
            assertNull(f.listener);
            f.session("a", Phase.PAUSED);
            assertEquals(1, f.launches);
            assertTrue(f.commands.isEmpty());
            relay.request(MediaCommand.PLAY);
            assertEquals(Collections.singletonList("a:PLAY"), f.commands);
        }
    }

    @Test void allCommandsRejectFailedOrAmbiguousDiscoveryBeforeAndDuringSearch() {
        for (MediaCommand command : MediaCommand.values()) {
            for (SessionSnapshot.Result outcome : new SessionSnapshot.Result[] {
                    SessionSnapshot.Result.FAILED, SessionSnapshot.Result.AMBIGUOUS }) {
                for (boolean waiting : new boolean[] { false, true }) {
                    Fixture f = new Fixture();
                    if (waiting) f.session("a", Phase.BUFFERING);
                    else f.snapshot = SessionSnapshot.of(outcome);
                    f.playback().request(command);
                    if (waiting) {
                        if (outcome == SessionSnapshot.Result.AMBIGUOUS)
                            f.stillActiveA = state(Phase.BUFFERING);
                        f.snapshot = SessionSnapshot.of(outcome);
                        f.listener.run();
                    }
                    f.session("a", withSkipActions(Phase.PLAYING, true, true));
                    assertTrue(f.commands.isEmpty());
                    assertEquals(0, f.launches);
                    assertNull(f.timer);
                    assertEquals(Collections.singletonList(outcome == SessionSnapshot.Result.FAILED
                            ? FailureReason.ACCESS : FailureReason.AMBIGUOUS), f.results);
                }
            }
        }
    }

    @Test void unavailableTransportActionWaitsWithoutChangingDirection() {
        for (MediaCommand command : TRANSPORT) {
            Fixture f = new Fixture();
            boolean play = command == MediaCommand.PLAY;
            Phase before = play ? Phase.PAUSED : Phase.PLAYING;
            f.session("a", new PlaybackState(before, !play, play, -1, 0, 0));
            f.playback().request(command);
            f.advance(29_999);
            assertTrue(f.commands.isEmpty());
            f.session("a", before);
            assertEquals(0, f.launches);
            assertEquals(Collections.singletonList("a:" + command), f.commands);
            assertTrue(f.results.isEmpty());
            assertEquals(before, f.published.phase);
            f.session("a", play ? Phase.PLAYING : Phase.PAUSED);
            assertEquals(Collections.singletonList(null), f.results);
        }
    }

    @Test void searchExpiryReleasesEveryCommandWithoutRetargeting() {
        for (MediaCommand command : MediaCommand.values()) {
            Fixture f = new Fixture();
            f.session("a", Phase.CONNECTING);
            PlaybackRelay relay = f.playback();
            relay.request(command);
            f.advance(29_999);
            assertTrue(f.results.isEmpty());
            f.advance(1);
            assertEquals(Collections.singletonList(FailureReason.SESSION_TIMEOUT), f.results);
            f.advance(1);
            f.session("a", withSkipActions(Phase.PAUSED, true, true));
            assertTrue(f.commands.isEmpty());
            assertEquals(0, f.launches);
            relay.request(MediaCommand.PLAY);
            assertEquals(Collections.singletonList("a:PLAY"), f.commands);
        }
    }

    @Test void lateConfirmationCannotReviveFailureOrAcknowledgeOppositeRequest() {
        for (MediaCommand first : TRANSPORT) {
            Fixture f = new Fixture();
            boolean play = first == MediaCommand.PLAY;
            Phase start = play ? Phase.PAUSED : Phase.PLAYING;
            Phase late = play ? Phase.PLAYING : Phase.PAUSED;
            MediaCommand opposite = play ? MediaCommand.PAUSE : MediaCommand.PLAY;
            f.session("a", start);
            PlaybackRelay relay = f.playback();
            relay.request(first);
            f.advance(19_999);
            assertTrue(f.results.isEmpty());
            assertEquals(start, f.published.phase);
            f.advance(1);
            assertEquals(Collections.singletonList(FailureReason.CONFIRMATION_TIMEOUT), f.results);
            f.advance(1);
            f.session("a", late);
            assertEquals(late, f.published.phase);
            relay.request(opposite);
            f.session("a", late);
            assertEquals(Collections.singletonList(FailureReason.CONFIRMATION_TIMEOUT), f.results);
            f.session("a", start);
            assertEquals(Arrays.asList(FailureReason.CONFIRMATION_TIMEOUT, null), f.results);
            assertEquals(Arrays.asList("a:" + first, "a:" + opposite), f.commands);
        }
    }

    @Test void deadlineAndStateAtSameInstantRespectDispatchOrder() {
        for (boolean timeoutFirst : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.session("a", Phase.PAUSED);
            f.playback().request(MediaCommand.PLAY);
            f.now = 20_000;
            if (timeoutFirst) f.advance(0);
            f.session("a", Phase.PLAYING);
            f.advance(0);
            assertEquals(Collections.singletonList(timeoutFirst
                    ? FailureReason.CONFIRMATION_TIMEOUT : null), f.results);
            assertEquals(Phase.PLAYING, f.published.phase);
            assertEquals(Collections.singletonList("a:PLAY"), f.commands);
        }
    }

    @Test void allReentrantPairsAreDiscardedEvenWhenSendFails() {
        for (MediaCommand first : MediaCommand.values()) {
            for (MediaCommand second : MediaCommand.values()) {
                for (boolean failure : new boolean[] { false, true }) {
                    Fixture f = new Fixture();
                    PlaybackRelay relay = f.playback();
                    f.session("a", withSkipActions(first == MediaCommand.PAUSE
                            ? Phase.PLAYING : Phase.PAUSED, true, true));
                    f.sendFails = failure;
                    f.duringSend = () -> relay.request(second);
                    relay.request(first);
                    f.duringSend = () -> {};
                    f.sendFails = false;
                    f.session("a", withSkipActions(first == MediaCommand.PAUSE
                            ? Phase.PAUSED : Phase.PLAYING, true, true));
                    assertNull(f.timer);
                    f.advance(30_001);
                    assertEquals(Collections.singletonList("a:" + first), f.commands, first + "/" + second);
                    if (failure) assertEquals(Collections.singletonList(FailureReason.SEND), f.results);
                    else if (first == MediaCommand.PLAY || first == MediaCommand.PAUSE)
                        assertEquals(Collections.singletonList(null), f.results);
                    else assertTrue(f.results.isEmpty());
                    relay.request(MediaCommand.NEXT);
                    assertEquals(Arrays.asList("a:" + first, "a:NEXT"), f.commands);
                    assertEquals(0, f.launches);
                }
            }
        }
    }

    @Test void everyConcurrentCommandLeavesConfirmationAndPublicationIntact() {
        for (MediaCommand first : TRANSPORT) {
            for (MediaCommand second : MediaCommand.values()) {
                Fixture f = new Fixture();
                PlaybackRelay relay = f.playback();
                Phase initial = first == MediaCommand.PLAY ? Phase.PAUSED : Phase.PLAYING;
                f.session("a", withSkipActions(initial, true, true));
                relay.request(first);
                Runnable expiry = f.timer;
                f.advance(19_999);
                relay.request(second);
                assertSame(expiry, f.timer);
                assertEquals(20_000, f.deadline);
                assertTrue(f.results.isEmpty());
                assertFalse(f.publications.isEmpty());
                for (Phase phase : f.publications) assertEquals(initial, phase);
                f.session("a", first == MediaCommand.PLAY ? Phase.PLAYING : Phase.PAUSED);
                f.advance(1);
                assertEquals(Collections.singletonList(null), f.results);
                assertEquals(Collections.singletonList("a:" + first), f.commands);
                assertEquals(0, f.launches);
            }
        }
    }

    @Test void skipsUseLatestIndependentCapabilitiesWithoutWaitingForTrack() {
        for (MediaCommand command : SKIPS) {
            for (Phase phase : new Phase[] { Phase.PLAYING, Phase.PAUSED }) {
                for (int mask = 0; mask < 4; mask++) {
                    boolean next = (mask & 1) != 0;
                    boolean previous = (mask & 2) != 0;
                    Fixture f = new Fixture();
                    f.session("a", withSkipActions(Phase.BUFFERING, !next, !previous));
                    f.playback().request(command);
                    assertTrue(f.commands.isEmpty());
                    f.session("a", withSkipActions(phase, next, previous));
                    boolean allowed = command == MediaCommand.NEXT ? next : previous;
                    assertEquals(allowed ? Collections.singletonList("a:" + command)
                            : Collections.emptyList(), f.commands);
                    assertNull(f.timer);
                    assertNull(f.listener);
                    assertTrue(f.results.isEmpty());
                    assertEquals(0, f.launches);
                }
            }
        }
    }

    @Test void replacementDuringConfirmationRequiresFreshDemandAndRejectsOldCallbacks() {
        for (MediaCommand first : TRANSPORT) {
            Fixture f = new Fixture();
            PlaybackRelay relay = f.playback();
            f.session("a", first == MediaCommand.PLAY ? Phase.PAUSED : Phase.PLAYING);
            relay.request(first);
            Runnable oldTimer = f.timer;
            Runnable oldListener = f.listener;
            f.session("b", Phase.PAUSED);
            assertEquals(Collections.singletonList(FailureReason.LOST), f.results);
            assertEquals(PlaybackState.FALLBACK, f.published);
            assertEquals(Collections.singletonList("a:" + first), f.commands);
            relay.request(MediaCommand.PLAY);
            int count = f.publications.size();
            oldListener.run();
            oldTimer.run();
            assertEquals(count, f.publications.size());
            assertEquals("b", f.observed);
            f.session("b", Phase.PLAYING);
            assertEquals(Arrays.asList(FailureReason.LOST, null), f.results);
            assertEquals(Arrays.asList("a:" + first, "b:PLAY"), f.commands);
        }
    }

    @Test void activationRestorationAndOffNeverGenerateOrReplayCommands() {
        for (boolean confirmation : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.persisted = true;
            RelayService service = f.service();
            service.connectionChanged(true);
            service.refresh();
            f.session("a", confirmation ? Phase.PAUSED : Phase.CONNECTING);
            assertTrue(f.commands.isEmpty());
            service.command(MediaCommand.PLAY);
            Runnable lateTimer = f.timer;
            Runnable lateListener = f.listener;
            service.setEnabled(false);
            f.save(true);
            for (MediaCommand command : MediaCommand.values()) service.command(command);
            service.setEnabled(true);
            f.save(true);
            f.session("a", Phase.PLAYING);
            lateListener.run();
            lateTimer.run();
            assertNull(f.timer);
            assertNull(f.listener);
            assertEquals(PlaybackState.FALLBACK, f.published);
            assertEquals(0, f.launches);
            assertEquals(confirmation ? Collections.singletonList("a:PLAY")
                    : Collections.emptyList(), f.commands);
        }
    }

    @Test void serviceKeepsOnAndReportsDistinctTimeoutReasonsUntilSuccess() {
        for (boolean confirmation : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.persisted = true;
            RelayService service = f.service();
            service.connectionChanged(true);
            if (confirmation) f.session("a", Phase.PAUSED);
            service.command(MediaCommand.PLAY);
            f.advance(confirmation ? 20_000 : 30_000);
            assertEquals(Boolean.TRUE, f.view.intention);
            assertEquals(RelayState.Status.UNAVAILABLE, f.view.status);
            assertEquals(confirmation ? FailureReason.CONFIRMATION_TIMEOUT.message
                    : FailureReason.SESSION_TIMEOUT.message, f.view.reason);
            f.session("a", Phase.PLAYING);
            assertEquals(RelayState.Status.UNAVAILABLE, f.view.status);
            service.command(MediaCommand.PAUSE);
            f.session("a", Phase.PAUSED);
            assertEquals(RelayState.Status.NORMAL, f.view.status);
            assertEquals(confirmation ? Arrays.asList("a:PLAY", "a:PAUSE")
                    : Collections.singletonList("a:PAUSE"), f.commands);
        }
    }

    @Test void ambiguityMasksSkipsOnStillLinkedSessionWithoutLosingPlayback() {
        Fixture f = new Fixture();
        f.session("a", withSkipActions(Phase.PLAYING, true, true));
        PlaybackRelay relay = f.playback();
        relay.request(MediaCommand.PLAY);
        f.stillActiveA = f.snapshot.state;
        f.snapshot = SessionSnapshot.of(SessionSnapshot.Result.AMBIGUOUS);
        f.listener.run();
        assertEquals(Phase.PLAYING, f.published.phase);
        assertFalse(f.published.next);
        assertFalse(f.published.previous);
        relay.request(MediaCommand.NEXT);
        assertEquals(Arrays.asList(null, FailureReason.AMBIGUOUS), f.results);
        f.stillActiveA = null;
        f.session("a", withSkipActions(Phase.PAUSED, true, false));
        assertEquals(Phase.PAUSED, f.published.phase);
        assertTrue(f.published.next);
        assertFalse(f.published.previous);
        assertEquals(Collections.singletonList("a:PLAY"), f.commands);
    }

    @Test void searchAtDeadlineCannotReplayAfterTimeoutWins() {
        for (boolean timeoutFirst : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.playback().request(MediaCommand.PAUSE);
            f.now = 30_000;
            if (timeoutFirst) f.advance(0);
            f.session("a", Phase.PAUSED);
            f.advance(0);
            f.session("a", Phase.PLAYING);
            assertEquals(1, f.launches);
            assertEquals(timeoutFirst ? Collections.emptyList()
                    : Collections.singletonList("a:PLAY"), f.commands);
            assertEquals(Collections.singletonList(timeoutFirst
                    ? FailureReason.SESSION_TIMEOUT : null), f.results);
            assertNull(f.timer);
        }
    }

    @Test void disappearingTokenBetweenDiscoveryAndSendNeverReceivesAnOrder() {
        for (MediaCommand command : MediaCommand.values()) {
            Fixture f = new Fixture();
            f.session("a", withSkipActions(Phase.PAUSED, true, true));
            f.onObserve = () -> f.snapshot = SessionSnapshot.of(SessionSnapshot.Result.ABSENT);
            f.playback().request(command);
            assertEquals(Collections.singletonList(FailureReason.LOST), f.results);
            assertTrue(f.commands.isEmpty());
            assertEquals(0, f.launches);
            assertNull(f.timer);
            assertNull(f.observed);
        }
    }

    @Test void disappearanceDuringSendDoesNotRetryOrConfirm() {
        for (MediaCommand command : TRANSPORT) {
            Fixture f = new Fixture();
            f.session("a", command == MediaCommand.PLAY ? Phase.PAUSED : Phase.PLAYING);
            f.duringSend = () -> f.snapshot = SessionSnapshot.of(SessionSnapshot.Result.ABSENT);
            f.playback().request(command);
            f.session("b", Phase.PLAYING);
            f.advance(30_001);
            assertEquals(Collections.singletonList(FailureReason.LOST), f.results);
            assertEquals(PlaybackState.FALLBACK, f.published);
            assertEquals(Collections.singletonList("a:" + command), f.commands);
            assertNull(f.timer);
        }
    }

    @Test void nativeLossAfterSuccessRestoresFallbackWithoutRelinking() {
        Fixture f = new Fixture();
        f.session("a", Phase.PAUSED);
        f.duringSend = () -> f.snapshot = SessionSnapshot.unique("a", state(Phase.PLAYING));
        f.playback().request(MediaCommand.PLAY);
        assertEquals(Phase.PLAYING, f.published.phase);
        assertNull(f.timer);
        f.session("b", Phase.PLAYING);
        assertEquals(Phase.PAUSED, f.published.phase);
        assertTrue(f.published.play);
        assertFalse(f.published.pause);
        assertNull(f.listener);
        assertNull(f.observed);
        assertEquals(Collections.singletonList(null), f.results);
        assertEquals(Collections.singletonList("a:PLAY"), f.commands);
    }

    @Test void accessLossDuringConfirmationCancelsObservationAndRejectsLateSuccess() {
        Fixture f = new Fixture();
        f.session("a", Phase.PLAYING);
        f.playback().request(MediaCommand.PAUSE);
        Runnable stale = f.listener;
        f.snapshot = SessionSnapshot.of(SessionSnapshot.Result.FAILED);
        stale.run();
        f.session("a", Phase.PAUSED);
        stale.run();
        f.advance(20_001);
        assertEquals(Collections.singletonList(FailureReason.ACCESS), f.results);
        assertEquals(PlaybackState.FALLBACK, f.published);
        assertEquals(Collections.singletonList("a:PAUSE"), f.commands);
        assertEquals(0, f.launches);
        assertNull(f.listener);
    }

    @Test void activationOnlyBecomesEffectiveAfterSuccessfulSaveAndSurvivesRecreation() {
        for (boolean success : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.persisted = false;
            RelayService service = f.service();
            service.connectionChanged(true);
            service.setEnabled(true);
            assertTrue(f.view.saving);
            assertEquals(Boolean.FALSE, f.view.intention);
            service.command(MediaCommand.PLAY);
            assertEquals(0, f.activations);
            f.save(success);
            assertEquals(Boolean.valueOf(success), f.persisted);
            assertEquals(success ? 1 : 0, f.activations);
            if (!success) assertTrue(f.view.reason.contains("enregistrer"));
            service.connectionChanged(false);
            RelayService recreated = f.service();
            recreated.connectionChanged(true);
            assertEquals(Boolean.valueOf(success), f.view.intention);
            assertEquals(success ? RelayState.Status.NORMAL : RelayState.Status.DISABLED, f.view.status);
            assertEquals(success ? 1 : 0, f.activations - f.releases);
            assertEquals(0, f.launches);
            assertTrue(f.commands.isEmpty());
        }
    }

    @Test void pendingOffBlocksDeliveryAndFailedSaveRestoresOnlyPriorIntention() {
        for (boolean success : new boolean[] { false, true }) {
            Fixture f = new Fixture();
            f.persisted = true;
            RelayService service = f.service();
            service.connectionChanged(true);
            f.session("a", Phase.PAUSED);
            service.command(MediaCommand.PLAY);
            Runnable stale = f.listener;
            service.setEnabled(false);
            assertTrue(f.view.saving);
            assertNull(f.timer);
            assertNull(f.listener);
            for (MediaCommand command : MediaCommand.values()) service.command(command);
            service.connectionChanged(false);
            service.connectionChanged(true);
            assertEquals(0, f.activations - f.releases);
            f.save(success);
            stale.run();
            assertEquals(Boolean.valueOf(!success), f.persisted);
            assertEquals(f.persisted, f.view.intention);
            assertEquals(success ? RelayState.Status.DISABLED : RelayState.Status.ERROR, f.view.status);
            assertEquals(success ? 0 : 1, f.activations - f.releases);
            assertEquals(Collections.singletonList("a:PLAY"), f.commands);
            assertEquals(0, f.launches);
        }
    }

    @Test void missingPrerequisitesBlockConfigurationAndRevocationCancelsPendingCommand() {
        for (String missing : new String[] { "Spotify", "notifications", "superposition" }) {
            Fixture f = new Fixture();
            f.installed = !missing.equals("Spotify");
            f.notifications = !missing.equals("notifications");
            f.overlay = !missing.equals("superposition");
            RelayService service = f.service();
            service.connectionChanged(true);
            service.configure();
            assertFalse(f.view.ready());
            assertNull(f.requested);
            assertNull(f.view.intention);
            f.installed = f.notifications = f.overlay = true;
            service.configure();
            f.save(true);
            f.session("a", Phase.CONNECTING);
            service.command(MediaCommand.PAUSE);
            Runnable stale = f.listener;
            f.installed = !missing.equals("Spotify");
            f.notifications = !missing.equals("notifications");
            f.overlay = !missing.equals("superposition");
            service.refresh();
            assertEquals(RelayState.Status.ERROR, f.view.status);
            assertTrue(f.view.reason.contains(missing));
            assertEquals(Boolean.TRUE, f.view.intention);
            assertEquals(1, f.releases);
            assertNull(f.timer);
            assertNull(f.listener);
            f.session("a", Phase.PLAYING);
            service.command(MediaCommand.PAUSE);
            f.installed = f.notifications = f.overlay = true;
            service.refresh();
            service.refresh();
            stale.run();
            assertEquals(RelayState.Status.NORMAL, f.view.status);
            assertFalse(f.view.reason.contains(missing));
            assertEquals(2, f.activations);
            assertTrue(f.commands.isEmpty());
            assertEquals(0, f.launches);
            service.command(MediaCommand.PAUSE);
            assertEquals(Collections.singletonList("a:PAUSE"), f.commands);
        }
    }

    @Test void reconnectRejectsOldCallbacksAndDetachedViewStopsReceivingUpdates() {
        Fixture f = new Fixture();
        f.persisted = true;
        RelayService service = f.service();
        List<RelayState> oldView = new ArrayList<>();
        Consumer<RelayState> observer = oldView::add;
        service.observe(observer);
        service.connectionChanged(true);
        assertEquals(RelayState.Status.NORMAL, oldView.get(oldView.size() - 1).status);
        f.session("a", Phase.PAUSED);
        service.command(MediaCommand.PLAY);
        Runnable stale = f.listener;
        service.unobserve(observer);
        int detached = oldView.size();
        service.connectionChanged(false);
        assertEquals(RelayState.Status.UNAVAILABLE, f.view.status);
        assertEquals(Boolean.TRUE, f.view.intention);
        assertNull(f.timer);
        service.connectionChanged(true);
        service.connectionChanged(true);
        f.session("b", Phase.PLAYING);
        stale.run();
        assertEquals(detached, oldView.size());
        assertEquals(2, f.activations);
        assertEquals(1, f.releases);
        assertEquals(RelayState.Status.NORMAL, f.view.status);
        assertEquals(PlaybackState.FALLBACK, f.published);
        assertEquals(Collections.singletonList("a:PLAY"), f.commands);
    }

    @Test void delayedInitialLoadBlocksConfigurationAndCommandsUntilRestored() {
        Fixture f = new Fixture();
        f.persisted = true;
        f.deferLoad = true;
        RelayService service = f.service();
        service.connectionChanged(true);
        service.configure();
        service.setEnabled(false);
        service.command(MediaCommand.PLAY);
        assertTrue(f.view.saving);
        assertNull(f.requested);
        assertEquals(0, f.activations);
        f.deferLoad = false;
        f.pendingLoad.accept(f.persisted);
        assertEquals(Boolean.TRUE, f.view.intention);
        assertEquals(RelayState.Status.NORMAL, f.view.status);
        assertEquals(1, f.activations);
        assertEquals(0, f.launches);
        assertTrue(f.commands.isEmpty());
    }

    @Test void failedActivationKeepsIntentionAndRecoversWithoutImplicitPlay() {
        Fixture f = new Fixture();
        f.persisted = true;
        f.activationFails = true;
        RelayService service = f.service();
        service.connectionChanged(true);
        service.command(MediaCommand.PLAY);
        assertEquals(Boolean.TRUE, f.view.intention);
        assertEquals(RelayState.Status.ERROR, f.view.status);
        assertTrue(f.view.reason.contains("session de secours"));
        assertEquals(0, f.activations);
        f.activationFails = false;
        service.refresh();
        service.refresh();
        assertEquals(RelayState.Status.NORMAL, f.view.status);
        assertEquals(1, f.activations);
        assertEquals(0, f.launches);
        assertTrue(f.commands.isEmpty());
    }
}

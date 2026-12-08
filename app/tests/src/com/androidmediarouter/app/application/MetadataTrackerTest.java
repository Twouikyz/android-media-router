package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.SessionSnapshot;
import com.androidmediarouter.app.model.TrackMetadata;
import org.junit.jupiter.api.Test;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

final class MetadataTrackerTest {
    private static final TrackMetadata FIRST = new TrackMetadata("Piste A", "Interprète A");
    private static final TrackMetadata SECOND = new TrackMetadata("Piste B", "Interprète B");

    @Test void followsAnExistingSessionAtActivationWithoutAnyCommand() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.tracker.setEnabled(true);
        assertTrue(f.publications.isEmpty(), "Le suivi démarre hors du chemin d’activation");
        f.drain();
        assertEquals(Collections.singletonList(FIRST), f.publications);
        assertEquals(1, f.session.subscriptions);
        f.tracker.setEnabled(true);
        f.drain();
        assertEquals(1, f.subscriptions);
    }

    @Test void normalizesEachMissingFieldWithoutBorrowingFromPreviousTrack() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.enable();
        f.session.update(new TrackMetadata("Titre seul", null));
        f.session.update(new TrackMetadata("  ", "Artiste seul"));
        f.session.update(new TrackMetadata(null, null));
        assertEquals(Arrays.asList(FIRST, new TrackMetadata("Titre seul", "Artiste inconnu"),
                new TrackMetadata("Titre inconnu", "Artiste seul"),
                new TrackMetadata("Titre inconnu", "Artiste inconnu")), f.publications);
    }

    @Test void absenceAndAmbiguityLeaveFallbackOrLatestAndAllowRecovery() {
        Fixture f = new Fixture();
        f.enable();
        assertTrue(f.publications.isEmpty(), "Le libellé de secours appartient à la session du relais");
        f.session = new Session("a", FIRST);
        f.signal();
        Session previous = f.session;
        f.ambiguous = true;
        f.signal();
        assertEquals(1, previous.unsubscriptions);
        f.ambiguous = false;
        f.session = null;
        f.signal();
        assertEquals(Collections.singletonList(FIRST), f.publications);
        f.session = new Session("b", SECOND);
        f.signal();
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
    }

    @Test void staleCallbackCannotPublishOldDataEvenBeforeTheListEventArrives() {
        Fixture f = new Fixture();
        Session old = new Session("a", FIRST);
        f.session = old;
        f.enable();
        Runnable late = old.changed;
        Runnable lateDestroyed = old.destroyed;
        f.session = new Session("b", SECOND);
        old.data = new TrackMetadata("Obsolète", null);
        late.run();
        late.run();
        lateDestroyed.run();
        f.signal();
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
        assertEquals(1, old.unsubscriptions);
        assertEquals(1, f.session.subscriptions);
    }

    @Test void destroyedSessionIsIgnoredEvenIfSystemStillListsItsToken() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.enable();
        f.session.destroyed.run();
        f.signal();
        assertEquals(1, f.session.subscriptions);
        assertEquals(1, f.session.unsubscriptions);
        assertEquals(Collections.singletonList(FIRST), f.publications);
        f.session = new Session("b", SECOND);
        f.signal();
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
    }

    @Test void identicalPairsAndNullDataDoNotRepublish() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.enable();
        f.session.update(new TrackMetadata(FIRST.title, FIRST.artist));
        f.session.update(null);
        f.signal();
        f.session = new Session("b", FIRST);
        f.signal();
        assertEquals(Collections.singletonList(FIRST), f.publications);
    }

    @Test void offDetachesAndOnRepublishesLatestToTheNewFallbackSession() {
        Fixture f = new Fixture();
        Session initial = new Session("a", FIRST);
        f.session = initial;
        f.enable();
        Runnable lateList = f.changed;
        Runnable lateTrack = initial.changed;
        f.tracker.setEnabled(false);
        initial.data = SECOND;
        lateList.run();
        lateTrack.run();
        f.drain();
        assertEquals(1, f.unsubscriptions);
        assertEquals(1, initial.unsubscriptions);
        assertEquals(Collections.singletonList(FIRST), f.publications);
        f.session = null;
        f.enable();
        assertEquals(Arrays.asList(FIRST, FIRST), f.publications);
    }

    @Test void rapidOffBeforeDeferredStartNeverSubscribes() {
        Fixture f = new Fixture();
        f.tracker.setEnabled(true);
        f.tracker.setEnabled(false);
        f.drain();
        assertEquals(0, f.subscriptions);
        assertTrue(f.publications.isEmpty());
    }

    @Test void accessAndMetadataReadErrorsRetainLatestAndRecoverOnEvents() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.enable();
        f.lookupFails = true;
        f.signal();
        assertEquals(1, f.session.unsubscriptions);
        f.lookupFails = false;
        f.session.readFails = true;
        f.signal();
        assertEquals(Collections.singletonList(FIRST), f.publications);
        assertEquals(2, f.session.subscriptions);
        f.session.readFails = false;
        f.session.update(SECOND);
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
        assertEquals(2, f.diagnostic.size());
    }

    @Test void publicationAndCleanupFailuresDoNotInterruptCommandsOrExposePayload() {
        Fixture f = new Fixture();
        CommandPort commands = new CommandPort();
        List<PlaybackState> playback = new ArrayList<>();
        PlaybackRelay relay = new PlaybackRelay(commands, (delay, callback) -> () -> {},
                30_000, 20_000, playback::add, ignored -> {}, ignored -> {});
        f.session = new Session("metadata-token", FIRST);
        f.publishFails = true;
        f.enable();
        assertTrue(commands.sent.isEmpty());
        assertTrue(playback.isEmpty());
        relay.request(MediaCommand.PLAY);
        f.session.update(SECOND);
        relay.request(MediaCommand.NEXT);
        assertEquals(Collections.singletonList(MediaCommand.PLAY), commands.sent,
                "La tentative Play est encore en cours");
        commands.confirmPlay();
        relay.request(MediaCommand.NEXT);
        f.session.detachFails = true;
        f.cancelFails = true;
        f.tracker.setEnabled(false);
        f.drain();
        relay.request(MediaCommand.PAUSE);
        assertEquals(Arrays.asList(MediaCommand.PLAY, MediaCommand.NEXT, MediaCommand.PAUSE), commands.sent);
        assertEquals(4, f.diagnostic.size());
        assertFalse(String.join(" ", f.diagnostic).contains("payload-secret"));
    }

    @Test void positiveDurationIsPublishedInMillisecondsWithoutConversion() {
        Fixture f = new Fixture();
        f.session = new Session("a", new TrackMetadata("Piste A", "Interprète A", 245_678));
        f.enable();
        assertEquals(245_678L, f.publications.get(0).durationMs.getAsLong());
    }

    @Test void missingZeroAndNegativeDurationsAreAbsentAndEquivalent() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.enable();
        f.session.update(new TrackMetadata(FIRST.title, FIRST.artist, 0));
        f.session.update(new TrackMetadata(FIRST.title, FIRST.artist, -1));
        assertEquals(Collections.singletonList(FIRST), f.publications);
        assertFalse(f.publications.get(0).durationMs.isPresent());
    }

    @Test void changedTrackCarriesItsOwnDurationInTheSamePublication() {
        Fixture f = new Fixture();
        TrackMetadata first = new TrackMetadata(FIRST.title, FIRST.artist, 200_000);
        TrackMetadata second = new TrackMetadata(SECOND.title, SECOND.artist, 180_000);
        f.session = new Session("a", first);
        f.enable();
        f.session.update(second);
        assertEquals(Arrays.asList(first, second), f.publications);
        assertEquals(180_000L, f.publications.get(1).durationMs.getAsLong());
    }

    @Test void changedTrackWithoutDurationCannotInheritPreviousDuration() {
        Fixture f = new Fixture();
        TrackMetadata first = new TrackMetadata(FIRST.title, FIRST.artist, 200_000);
        f.session = new Session("a", first);
        f.enable();
        f.session.update(SECOND);
        assertEquals(Arrays.asList(first, SECOND), f.publications);
        assertFalse(f.publications.get(1).durationMs.isPresent());
    }

    @Test void durationAloneTriggersPublicationButIdenticalTripletDoesNot() {
        Fixture f = new Fixture();
        TrackMetadata available = new TrackMetadata(FIRST.title, FIRST.artist, 200_000);
        TrackMetadata corrected = new TrackMetadata(FIRST.title, FIRST.artist, 201_000);
        f.session = new Session("a", FIRST);
        f.enable();
        f.session.update(available);
        f.session.update(new TrackMetadata(FIRST.title, FIRST.artist, 200_000));
        f.session.update(corrected);
        f.session.update(FIRST);
        assertEquals(Arrays.asList(FIRST, available, corrected, FIRST), f.publications);
    }

    @Test void durationUpdatesNeitherConfirmPlayNorReleaseTheConcurrencyGuard() {
        Fixture f = new Fixture();
        CommandPort commands = new CommandPort();
        List<PlaybackState> playback = new ArrayList<>();
        PlaybackRelay relay = new PlaybackRelay(commands, (delay, callback) -> () -> {},
                30_000, 20_000, playback::add, ignored -> {}, ignored -> {});
        f.session = new Session("metadata-token", FIRST);
        f.enable();
        assertTrue(commands.sent.isEmpty());
        relay.request(MediaCommand.PLAY);
        int statesBefore = playback.size();
        f.session.update(new TrackMetadata(FIRST.title, FIRST.artist, 200_000));
        relay.request(MediaCommand.NEXT);
        assertEquals(Collections.singletonList(MediaCommand.PLAY), commands.sent);
        assertEquals(statesBefore, playback.size());
        commands.confirmPlay();
        relay.request(MediaCommand.NEXT);
        assertEquals(Arrays.asList(MediaCommand.PLAY, MediaCommand.NEXT), commands.sent);
    }

    private static final class Fixture implements MetadataTracker.Source {
        final ArrayDeque<Runnable> events = new ArrayDeque<>();
        final List<TrackMetadata> publications = new ArrayList<>();
        final List<String> diagnostic = new ArrayList<>();
        final MetadataTracker tracker = new MetadataTracker(this, value -> {
            if (publishFails()) throw new IllegalStateException("payload-secret");
            publications.add(value);
        }, diagnostic::add, events::add);
        Session session;
        Runnable changed;
        int subscriptions;
        int unsubscriptions;
        boolean ambiguous;
        boolean lookupFails;
        boolean publishFails;
        boolean cancelFails;

        private boolean publishFails() { return publishFails; }

        void enable() {
            tracker.setEnabled(true);
            drain();
        }

        void drain() {
            while (!events.isEmpty()) events.removeFirst().run();
        }

        void signal() { changed.run(); }

        @Override public Runnable subscribe(Runnable sessionsChanged) {
            subscriptions++;
            changed = sessionsChanged;
            return () -> {
                unsubscriptions++;
                if (cancelFails) throw new IllegalStateException("payload-secret");
            };
        }

        @Override public Session uniqueSession() {
            assertNotNull(changed, "Le suivi précède la consultation initiale");
            if (lookupFails) throw new SecurityException("payload-secret");
            return ambiguous ? null : session;
        }
    }

    private static final class Session implements MetadataTracker.Session {
        final String token;
        TrackMetadata data;
        Runnable changed;
        Runnable destroyed;
        int subscriptions;
        int unsubscriptions;
        boolean readFails;
        boolean detachFails;

        Session(String token, TrackMetadata data) {
            this.token = token;
            this.data = data;
        }

        void update(TrackMetadata next) {
            data = next;
            changed.run();
        }

        @Override public Object token() { return token; }

        @Override public TrackMetadata read() {
            if (readFails) throw new IllegalStateException("payload-secret");
            return data;
        }

        @Override public Runnable subscribe(Runnable metadataChanged, Runnable sessionDestroyed) {
            subscriptions++;
            changed = metadataChanged;
            destroyed = sessionDestroyed;
            return () -> {
                unsubscriptions++;
                if (detachFails) throw new IllegalStateException("payload-secret");
            };
        }
    }

    private static final class CommandPort implements Ports.SpotifyPort {
        private Runnable changed;
        private PlaybackState.Phase phase = PlaybackState.Phase.PAUSED;
        final List<MediaCommand> sent = new ArrayList<>();

        void confirmPlay() {
            phase = PlaybackState.Phase.PLAYING;
            changed.run();
        }

        @Override public void subscribe(Runnable changed) { this.changed = changed; }

        @Override public SessionSnapshot snapshot() {
            return SessionSnapshot.unique("command-token", activeState("command-token"));
        }

        @Override public PlaybackState activeState(String token) {
            return new PlaybackState(phase, true, true, true, true, -1, 0, 0);
        }

        @Override public void observe(String token) {}
        @Override public void unsubscribe() { changed = null; }
        @Override public boolean launch() { throw new AssertionError("Lancement inattendu"); }
        @Override public void send(String token, MediaCommand command) { sent.add(command); }
    }
}

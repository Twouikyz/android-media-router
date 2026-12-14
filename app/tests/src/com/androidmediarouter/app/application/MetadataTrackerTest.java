package com.androidmediarouter.app.application;

import com.androidmediarouter.app.infra.MetadataCacheFile;
import com.androidmediarouter.app.model.FailureReason;
import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.SessionSnapshot;
import com.androidmediarouter.app.model.TrackMetadata;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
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

    @Test void cacheRestoresIntoARecreatedTrackerWithoutAnActiveSession() {
        MemoryStorage storage = new MemoryStorage();
        Fixture original = new Fixture(storage);
        original.session = new Session("a", FIRST);
        original.enable();
        assertNull(storage.track, "L’accès au disque est différé");
        original.drainDisk();
        assertEquals(FIRST, storage.track);
        assertEquals(1, storage.writes);
        Fixture recreated = new Fixture(storage);
        recreated.enable();
        recreated.drainDisk();
        recreated.drain();
        assertEquals(Collections.singletonList(FIRST), recreated.publications);
        assertEquals(1, storage.writes, "Une restauration ne réécrit pas le cache");
    }

    @Test void lateRestoreCannotReplaceNewSpotifyDataOrAffectItsPersistence() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        Fixture f = new Fixture(storage);
        f.enable();
        f.drainDisk(); // Deliver the restore callback later, after a fresh Spotify event.
        f.session = new Session("b", SECOND);
        f.signal();
        f.drain();
        f.drainDisk();
        assertEquals(Collections.singletonList(SECOND), f.publications);
        assertEquals(SECOND, storage.track);
    }

    @Test void lateRestoreFromAStoppedWatchCannotPublishIntoNewSession() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        Fixture f = new Fixture(storage);
        f.enable();
        f.drainDisk();
        f.tracker.setEnabled(false);
        f.enable();
        assertTrue(f.publications.isEmpty());
        f.drainDisk();
        f.drain();
        assertEquals(Collections.singletonList(FIRST), f.publications);
    }

    @Test void offOnAndSessionLossKeepPersistedTrioAndIgnoreLateEvent() {
        MemoryStorage storage = new MemoryStorage();
        Fixture f = new Fixture(storage);
        Session session = new Session("a", FIRST);
        f.session = session;
        f.enable();
        f.drainDisk();
        f.drain();
        Runnable late = session.changed;
        f.session = null;
        f.signal();
        f.tracker.setEnabled(false);
        f.drain();
        session.data = SECOND;
        late.run();
        f.enable();
        f.drainDisk();
        assertEquals(Arrays.asList(FIRST, FIRST), f.publications);
        assertEquals(FIRST, storage.track);
        assertEquals(1, storage.writes);
    }

    @Test void orderedWritesIncludeDurationOnlyAndItsRemovalAndDeduplicatePersistedValue() {
        MemoryStorage storage = new MemoryStorage();
        Fixture f = new Fixture(storage);
        TrackMetadata duration = new TrackMetadata(FIRST.title, FIRST.artist, 127_000);
        f.session = new Session("a", FIRST);
        f.enable();
        f.session.update(duration);
        f.session.update(new TrackMetadata(FIRST.title, FIRST.artist, 127_000));
        f.session.update(FIRST);
        f.session.update(FIRST);
        assertTrue(storage.history.isEmpty());
        f.drainDisk();
        assertEquals(Arrays.asList(FIRST, duration, FIRST), storage.history);
        assertEquals(FIRST, storage.track);
    }

    @Test void unreadableCacheKeepsFallbackAndWriteFailureCanBeRetried() {
        MemoryStorage storage = new MemoryStorage();
        storage.readFails = true;
        Fixture f = new Fixture(storage);
        f.enable();
        f.drainDisk();
        f.drain();
        assertTrue(f.publications.isEmpty());
        assertEquals(0, storage.writes);
        storage.readFails = false;
        storage.writeFails = true;
        f.session = new Session("a", SECOND);
        f.signal();
        f.drainDisk();
        assertEquals(Collections.singletonList(SECOND), f.publications);
        assertNull(storage.track);
        storage.writeFails = false;
        f.session.update(SECOND);
        f.drainDisk();
        assertEquals(SECOND, storage.track);
        assertEquals(2, storage.writes);
        assertEquals(2, f.diagnostic.size());
        assertFalse(String.join(" ", f.diagnostic).contains("payload-secret"));
    }

    @Test void failedWriteDoesNotChangeTheLastActuallyPersistedValue() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        Fixture f = new Fixture(storage);
        f.session = new Session("a", SECOND);
        storage.writeFails = true;
        f.enable();
        f.drainDisk();
        f.drain();
        assertEquals(FIRST, storage.track);
        storage.writeFails = false;
        f.session.update(FIRST);
        f.drainDisk();
        assertEquals(1, storage.writes, "FIRST était déjà durable");
        f.session.update(SECOND);
        f.drainDisk();
        assertEquals(SECOND, storage.track);
    }

    @Test void metadataAccessFailureCannotOverwriteTheCache() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        Fixture f = new Fixture(storage);
        f.session = new Session("a", SECOND);
        f.session.readFails = true;
        f.enable();
        f.drainDisk();
        f.drain();
        f.lookupFails = true;
        f.signal();
        f.drainDisk();
        assertEquals(Collections.singletonList(FIRST), f.publications);
        assertEquals(FIRST, storage.track);
        assertEquals(0, storage.writes);
    }

    @Test void cacheRestoreAndPersistenceFailureDoNotAlterCommandConcurrency() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        storage.writeFails = true;
        Fixture f = new Fixture(storage);
        CommandPort commands = new CommandPort();
        List<PlaybackState> playback = new ArrayList<>();
        PlaybackRelay relay = new PlaybackRelay(commands, (delay, callback) -> () -> {},
                30_000, 20_000, playback::add, ignored -> {}, ignored -> {});
        f.enable();
        f.drainDisk();
        f.drain();
        assertTrue(commands.sent.isEmpty());
        assertTrue(playback.isEmpty());
        relay.request(MediaCommand.PLAY);
        int statesBefore = playback.size();
        f.session = new Session("metadata-token", SECOND);
        f.signal();
        f.drainDisk();
        relay.request(MediaCommand.PREVIOUS);
        assertEquals(statesBefore, playback.size());
        assertEquals(Collections.singletonList(MediaCommand.PLAY), commands.sent);
        commands.confirmPlay();
        relay.request(MediaCommand.PREVIOUS);
        assertEquals(Arrays.asList(MediaCommand.PLAY, MediaCommand.PREVIOUS), commands.sent);
    }

    private static final class Fixture implements MetadataTracker.Source {
        final ArrayDeque<Runnable> events = new ArrayDeque<>();
        final ArrayDeque<Runnable> disk = new ArrayDeque<>();
        final List<TrackMetadata> publications = new ArrayList<>();
        final List<String> diagnostic = new ArrayList<>();
        final MetadataTracker tracker;
        Session session;
        Runnable changed;
        int subscriptions;
        int unsubscriptions;
        boolean ambiguous;
        boolean lookupFails;
        boolean publishFails;
        boolean cancelFails;
        boolean subscriptionFails;

        Fixture() { this(null); }

        Fixture(MetadataCache.Storage storage) {
            MetadataCache cache = storage == null ? null
                    : new MetadataCache(storage, disk::add, events::add, diagnostic::add);
            tracker = new MetadataTracker(this, value -> {
                if (publishFails) throw new IllegalStateException("payload-secret");
                publications.add(value);
            }, diagnostic::add, events::add, cache);
        }

        void enable() {
            tracker.setEnabled(true);
            drain();
        }

        void drain() {
            while (!events.isEmpty()) events.removeFirst().run();
        }

        void drainDisk() {
            while (!disk.isEmpty()) disk.removeFirst().run();
        }

        void signal() { changed.run(); }

        @Override public Runnable subscribe(Runnable sessionsChanged) {
            if (subscriptionFails) throw new IllegalStateException("payload-secret");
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

    private static final class MemoryStorage implements MetadataCache.Storage {
        TrackMetadata track;
        final List<TrackMetadata> history = new ArrayList<>();
        int writes;
        boolean readFails;
        boolean writeFails;

        @Override public TrackMetadata read() throws java.io.IOException {
            if (readFails) throw new java.io.IOException("payload-secret");
            return track;
        }

        @Override public void write(TrackMetadata value) throws java.io.IOException {
            writes++;
            if (writeFails) throw new java.io.IOException("payload-secret");
            track = value;
            history.add(value);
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

    @Test void eachSnapshotIsPublishedAndRestoredWithoutBorrowingFields() {
        for (String title : new String[] { null, "  ", "Titre B" }) {
            for (String artist : new String[] { null, "\t", "Artiste B" }) {
                for (long duration : new long[] { -1, 0, 1, 245_678 }) {
                    MemoryStorage storage = new MemoryStorage();
                    Fixture f = new Fixture(storage);
                    TrackMetadata old = new TrackMetadata("A", "X", 456);
                    f.session = new Session("a", old);
                    f.enable();
                    TrackMetadata next = new TrackMetadata(title, artist, duration);
                    f.session.update(next);
                    f.session.update(new TrackMetadata(title, artist, duration));
                    f.session.update(null);
                    f.session = null;
                    f.signal();
                    f.drainDisk();
                    f.drain();
                    assertEquals(Arrays.asList(old, next), f.publications);
                    assertEquals(f.publications, storage.history);
                    assertEquals(2, storage.writes);

                    Fixture recreated = new Fixture(storage);
                    recreated.enable();
                    recreated.drainDisk();
                    recreated.drain();
                    assertEquals(1, recreated.publications.size());
                    TrackMetadata restored = recreated.publications.get(0);
                    assertEquals("Titre B".equals(title) ? title : "Titre inconnu", restored.title);
                    assertEquals("Artiste B".equals(artist) ? artist : "Artiste inconnu", restored.artist);
                    assertEquals(duration > 0, restored.durationMs.isPresent());
                    if (duration > 0) assertEquals(duration, restored.durationMs.getAsLong());
                    assertEquals(2, storage.writes);
                }
            }
        }
    }

    @Test void delayedRestoreAndFailedWriteCannotConfirmOrReleasePlayOrPause() {
        for (MediaCommand command : new MediaCommand[] { MediaCommand.PLAY, MediaCommand.PAUSE }) {
            MemoryStorage storage = new MemoryStorage();
            storage.track = FIRST;
            storage.writeFails = true;
            Fixture f = new Fixture(storage);
            f.enable();
            f.drainDisk(); // FIRST is waiting on the event queue.
            CommandPort port = new CommandPort();
            boolean play = command == MediaCommand.PLAY;
            port.phase = play ? PlaybackState.Phase.PAUSED : PlaybackState.Phase.PLAYING;
            List<PlaybackState> states = new ArrayList<>();
            List<FailureReason> results = new ArrayList<>();
            List<Long> pending = new ArrayList<>();
            PlaybackRelay relay = new PlaybackRelay(port, (delay, callback) -> {
                pending.add(delay);
                return () -> pending.remove(Long.valueOf(delay));
            }, 30_000, 20_000, states::add, results::add, ignored -> {});
            relay.request(command);
            int before = states.size();
            f.session = new Session("a", SECOND);
            f.signal();
            f.drain();
            f.drainDisk();
            assertEquals(Collections.singletonList(SECOND), f.publications);
            assertEquals(FIRST, storage.track);
            assertEquals(1, storage.writes);
            storage.writeFails = false;
            f.session.update(new TrackMetadata(null, null, 123));
            f.drainDisk();
            assertEquals(123, storage.track.durationMs.getAsLong());
            for (MediaCommand concurrent : MediaCommand.values()) relay.request(concurrent);
            assertEquals(Collections.singletonList(command), port.sent);
            assertEquals(Collections.singletonList(20_000L), pending);
            assertTrue(results.isEmpty());
            assertEquals(before, states.size());
            port.phase = play ? PlaybackState.Phase.PLAYING : PlaybackState.Phase.PAUSED;
            port.changed.run();
            assertEquals(Collections.singletonList(null), results);
            assertTrue(pending.isEmpty());
            relay.request(MediaCommand.NEXT);
            assertEquals(Arrays.asList(command, MediaCommand.NEXT), port.sent);
            assertEquals(2, f.publications.size());
            assertEquals(2, storage.writes);
        }
    }

    @Test void metadataCannotPreventConfirmationTimeout() {
        Fixture f = new Fixture();
        f.session = new Session("a", FIRST);
        f.enable();
        CommandPort port = new CommandPort();
        port.phase = PlaybackState.Phase.PLAYING;
        List<FailureReason> results = new ArrayList<>();
        List<Runnable> timers = new ArrayList<>();
        PlaybackRelay relay = new PlaybackRelay(port, (delay, task) -> {
            timers.add(task);
            return () -> timers.remove(task);
        }, 30_000, 20_000, ignored -> {}, results::add, ignored -> {});
        relay.request(MediaCommand.PAUSE);
        Runnable expiry = timers.get(0);
        f.session.update(SECOND);
        f.session.destroyed.run();
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
        assertEquals(Collections.singletonList(expiry), timers);
        assertTrue(results.isEmpty());
        expiry.run();
        assertEquals(Collections.singletonList(FailureReason.CONFIRMATION_TIMEOUT), results);
        assertEquals(Collections.singletonList(MediaCommand.PAUSE), port.sent);
    }

    @Test void staleWatchCannotOverwriteNewTrioWhileDiskIsBehind() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = new TrackMetadata("Ancien", "Cache", 100);
        Fixture f = new Fixture(storage);
        Session old = new Session("a", FIRST);
        f.session = old;
        f.enable();
        f.disk.removeFirst().run(); // Restore is queued, FIRST is not yet durable.
        Runnable lateList = f.changed;
        Runnable lateChange = old.changed;
        Runnable lateDestruction = old.destroyed;
        f.tracker.setEnabled(false);
        f.session = new Session("b", SECOND);
        f.enable();
        old.data = new TrackMetadata("Obsolète", "X", 42);
        lateChange.run();
        lateDestruction.run();
        lateList.run();
        f.drainDisk();
        f.drain();
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
        assertEquals(f.publications, storage.history);
        assertEquals(SECOND, storage.track);
        assertEquals(1, old.unsubscriptions);
        assertEquals(1, f.session.subscriptions);
    }

    @Test void failedPublicationRetriesWithoutRewritingDurableTrio() {
        MemoryStorage storage = new MemoryStorage();
        Fixture f = new Fixture(storage);
        f.session = new Session("a", FIRST);
        f.publishFails = true;
        f.enable();
        f.drainDisk();
        f.drain();
        assertTrue(f.publications.isEmpty());
        assertEquals(FIRST, storage.track);
        f.publishFails = false;
        f.signal();
        f.drainDisk();
        assertEquals(Collections.singletonList(FIRST), f.publications);
        assertEquals(1, storage.writes);
        assertEquals(1, f.diagnostic.size());
        assertFalse(f.diagnostic.get(0).contains("payload-secret"));
    }

    @Test void rejectedDiskWorkLeavesDurableValueAndAllowsRetry() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        List<String> diagnostics = new ArrayList<>();
        java.util.concurrent.Executor disk = new java.util.concurrent.Executor() {
            int rejected;
            @Override public void execute(Runnable task) {
                if (rejected++ < 2) throw new java.util.concurrent.RejectedExecutionException("payload-secret");
                task.run();
            }
        };
        MetadataCache cache = new MetadataCache(storage, disk, Runnable::run, diagnostics::add);
        cache.restore(value -> fail("No read was performed"));
        cache.remember(SECOND);
        assertEquals(FIRST, storage.track);
        assertEquals(0, storage.writes);
        assertEquals(2, diagnostics.size());
        assertFalse(String.join(" ", diagnostics).contains("payload-secret"));
        cache.remember(SECOND);
        List<TrackMetadata> restored = new ArrayList<>();
        cache.restore(restored::add);
        assertEquals(Collections.singletonList(SECOND), restored);
        assertEquals(SECOND, storage.track);
        assertEquals(1, storage.writes);
    }

    @Test void failedSubscriptionStillAllowsCacheAndCleanReactivation() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        Fixture f = new Fixture(storage);
        f.subscriptionFails = true;
        f.enable();
        f.drainDisk();
        f.drain();
        assertEquals(Collections.singletonList(FIRST), f.publications);
        assertEquals(1, f.diagnostic.size());
        assertFalse(f.diagnostic.get(0).contains("payload-secret"));
        f.tracker.setEnabled(false);
        f.subscriptionFails = false;
        f.session = new Session("b", SECOND);
        f.enable();
        f.drainDisk();
        assertEquals(Arrays.asList(FIRST, SECOND), f.publications);
        assertEquals(Collections.singletonList(SECOND), storage.history);
    }

    @Test void corruptFileFallsBackThenUnknownTrioSurvivesRecreation(@TempDir Path directory) throws IOException {
        Path path = directory.resolve("track.bin");
        Files.write(path, new byte[] { 1, 2, 3 });
        Fixture f = new Fixture(new MetadataCacheFile(() -> path));
        f.enable();
        f.drainDisk();
        f.drain();
        assertTrue(f.publications.isEmpty());
        f.session = new Session("a", null);
        f.signal();
        assertTrue(f.publications.isEmpty());
        f.session.update(new TrackMetadata(" ", null, -1));
        f.drainDisk();
        f.tracker.setEnabled(false);
        f.drain();
        Fixture recreated = new Fixture(new MetadataCacheFile(() -> path));
        recreated.enable();
        recreated.drainDisk();
        recreated.drain();
        assertEquals(Collections.singletonList(new TrackMetadata("Titre inconnu", "Artiste inconnu")),
                recreated.publications);
        assertFalse(recreated.publications.get(0).durationMs.isPresent());
    }

    @Test void storageFailureAcrossOffOnDoesNotLeakOrReplaceDurableData() {
        MemoryStorage storage = new MemoryStorage();
        storage.track = FIRST;
        storage.writeFails = true;
        Fixture f = new Fixture(storage);
        TrackMetadata fresh = new TrackMetadata("private-title", "private-artist", 987654);
        f.session = new Session("a", fresh);
        f.enable();
        f.drainDisk();
        f.tracker.setEnabled(false);
        f.session = null;
        f.enable();
        assertEquals(Arrays.asList(fresh, fresh), f.publications);
        assertEquals(FIRST, storage.track);
        assertEquals(1, storage.writes);
        storage.writeFails = false;
        f.session = new Session("b", fresh);
        f.signal();
        f.drainDisk();
        assertEquals(Collections.singletonList(fresh), storage.history);
        assertEquals(2, storage.writes);
        assertEquals(2, f.publications.size());
        assertEquals(1, f.diagnostic.size());
        for (String secret : new String[] { fresh.title, fresh.artist, "987654", "payload-secret" })
            assertFalse(f.diagnostic.get(0).contains(secret));
    }
}

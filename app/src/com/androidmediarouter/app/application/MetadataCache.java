package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.TrackMetadata;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

public final class MetadataCache {
    public interface Storage {
        TrackMetadata read() throws IOException;
        void write(TrackMetadata track) throws IOException;
    }

    private final Storage storage;
    private final Executor disk;
    private final Executor events;
    private final Consumer<String> log;
    // Accessed only by the serial disk executor.
    private boolean loaded;
    private TrackMetadata persisted;

    public MetadataCache(Storage storage, Executor disk, Executor events, Consumer<String> log) {
        this.storage = storage;
        this.disk = disk;
        this.events = events;
        this.log = log;
    }

    public void restore(Consumer<TrackMetadata> restored) {
        enqueue(() -> {
            if (load()) {
                TrackMetadata track = persisted;
                events.execute(() -> restored.accept(track));
            }
        });
    }

    public void remember(TrackMetadata track) {
        enqueue(() -> {
            if (!load() || track.equals(persisted)) return;
            try {
                storage.write(track);
                persisted = track;
            } catch (IOException | RuntimeException error) {
                log.accept("Écriture du cache de métadonnées indisponible");
            }
        });
    }

    private boolean load() {
        if (loaded) return true;
        try {
            persisted = storage.read();
            loaded = true;
            return true;
        } catch (IOException | RuntimeException error) {
            log.accept("Lecture du cache de métadonnées indisponible");
            return false;
        }
    }

    private void enqueue(Runnable task) {
        try {
            disk.execute(task);
        } catch (RuntimeException error) {
            log.accept("Exécuteur du cache de métadonnées indisponible");
        }
    }
}

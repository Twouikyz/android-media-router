package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.TrackMetadata;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

/** Session callbacks run on the event executor. Persistent I/O is delegated to the cache. */
public final class MetadataTracker {
    public interface Source {
        Runnable subscribe(Runnable sessionsChanged);
        Session uniqueSession();
    }

    public interface Session {
        Object token();
        TrackMetadata read();
        Runnable subscribe(Runnable metadataChanged, Runnable destroyed);
    }

    private final Source source;
    private final Consumer<TrackMetadata> publish;
    private final Consumer<String> log;
    private final Executor events;
    private final MetadataCache cache;
    private Watch active;
    private TrackMetadata latest;

    public MetadataTracker(Source source, Consumer<TrackMetadata> publish, Consumer<String> log,
                           Executor events, MetadataCache cache) {
        this.source = source;
        this.publish = publish;
        this.log = log;
        this.events = events;
        this.cache = cache;
    }

    public void setEnabled(boolean enabled) {
        if (enabled == (active != null)) return;
        if (enabled) {
            Watch watch = new Watch();
            active = watch;
            events.execute(watch::start);
        } else {
            Watch previous = active;
            active = null;
            events.execute(previous::close);
        }
    }

    private final class Watch {
        private Observation observation;
        private Object destroyedToken;
        private Runnable unsubscribe;
        private TrackMetadata published;

        void start() {
            if (active != this) return;
            if (cache != null && latest == null) {
                cache.restore(restored -> {
                    if (active != this || latest != null || restored == null) return;
                    latest = restored;
                    publishLatest();
                });
            }
            try {
                unsubscribe = source.subscribe(this::refresh);
            } catch (RuntimeException error) {
                log.accept("Abonnement aux sessions pour les métadonnées indisponible");
                publishLatest();
                return;
            }
            refresh();
        }

        void refresh() {
            if (active != this) return;
            try {
                Session current = source.uniqueSession();
                if (current == null || current.token().equals(destroyedToken)) {
                    detach();
                } else {
                    if (observation == null || !current.token().equals(observation.token)) {
                        detach();
                        observe(current);
                    }
                    read(current);
                }
            } catch (RuntimeException error) {
                detach();
                log.accept("Lecture ou suivi des métadonnées indisponible");
            }
            publishLatest();
        }

        private void read(Session current) {
            try {
                TrackMetadata received = current.read();
                if (received != null) {
                    latest = received;
                    if (cache != null) cache.remember(received);
                }
            } catch (RuntimeException error) {
                // Keep the subscription so a later valid update can recover.
                log.accept("Lecture des métadonnées indisponible");
            }
        }

        private void observe(Session session) {
            Observation next = new Observation(session.token());
            observation = next;
            next.unsubscribe = session.subscribe(
                    () -> {
                        if (observation == next) refresh();
                    },
                    () -> {
                        if (active == this && observation == next) {
                            destroyedToken = next.token;
                            detach();
                            refresh();
                        }
                    });
        }

        private void publishLatest() {
            if (active != this || latest == null || latest.equals(published)) return;
            try {
                publish.accept(latest);
                published = latest;
            } catch (RuntimeException error) {
                published = null;
                log.accept("Publication des métadonnées indisponible");
            }
        }

        private void detach() {
            Observation previous = observation;
            observation = null;
            if (previous != null) closeSubscription(previous.unsubscribe);
        }

        void close() {
            detach();
            closeSubscription(unsubscribe);
        }
    }

    private void closeSubscription(Runnable cancel) {
        if (cancel == null) return;
        try {
            cancel.run();
        } catch (RuntimeException error) {
            log.accept("Retrait d’un écouteur de métadonnées indisponible");
        }
    }

    private static final class Observation {
        final Object token;
        Runnable unsubscribe;

        Observation(Object token) { this.token = token; }
    }
}

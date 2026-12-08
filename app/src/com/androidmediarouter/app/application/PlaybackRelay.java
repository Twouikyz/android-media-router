package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.SessionSnapshot;
import java.util.function.Consumer;

public final class PlaybackRelay {
    private final Ports.SpotifyPort spotify;
    private final Ports.SchedulerPort scheduler;
    private final long sessionTimeout;
    private final long confirmationTimeout;
    private final Consumer<PlaybackState> publish;
    private final Consumer<String> result;
    private final Consumer<String> log;
    private Attempt attempt;
    private String linked;
    private boolean subscribed;
    private int generation;
    private int sequence;

    public PlaybackRelay(Ports.SpotifyPort spotify, Ports.SchedulerPort scheduler, long sessionTimeout,
                         long confirmationTimeout, Consumer<PlaybackState> publish,
                         Consumer<String> result, Consumer<String> log) {
        this.spotify = spotify;
        this.scheduler = scheduler;
        this.sessionTimeout = sessionTimeout;
        this.confirmationTimeout = confirmationTimeout;
        this.publish = publish;
        this.result = result;
        this.log = log;
    }

    public void request(MediaCommand command) {
        if (attempt != null) {
            log.accept("Concurrence ignorée pendant #" + attempt.id);
            return;
        }
        Attempt current = new Attempt(++sequence, command);
        attempt = current;
        log.accept("#" + current.id + " début " + command);
        try {
            if (!subscribed) {
                int listenerGeneration = ++generation;
                subscribed = true;
                spotify.subscribe(() -> {
                    if (subscribed && generation == listenerGeneration) refresh(false);
                });
            }
            arm(current, sessionTimeout, "Session Spotify non disponible dans le délai");
            refresh(true);
        } catch (RuntimeException error) {
            failedAccess(error);
        }
    }

    private void refresh(boolean initial) {
        try {
            SessionSnapshot snapshot = spotify.snapshot();
            if (snapshot.result == SessionSnapshot.Result.FAILED) {
                failedAccess(null);
                return;
            }
            PlaybackState state = linked == null ? null : spotify.activeState(linked);
            if (linked != null && state == null) {
                boolean lostTarget = attempt != null && linked.equals(attempt.target);
                unlink();
                if (lostTarget) finish("La session Spotify a disparu");
            } else if (state != null) {
                publish.accept(state);
            }

            Attempt current = attempt;
            if (current != null) {
                if (current.sent) {
                    if (state != null && state.confirms(current.command)) finish(null);
                } else {
                    evaluate(current, snapshot, initial);
                }
            }
            releaseIfIdle();
        } catch (RuntimeException error) {
            failedAccess(error);
        }
    }

    private void evaluate(Attempt current, SessionSnapshot snapshot, boolean initial) {
        switch (snapshot.result) {
            case AMBIGUOUS:
                finish("Plusieurs sessions Spotify actives");
                return;
            case ABSENT:
                if (initial) {
                    if (current.command == MediaCommand.PAUSE) {
                        current.command = MediaCommand.PLAY;
                        log.accept("#" + current.id + " Pause → Play : absence de session confirmée");
                    }
                    log.accept("#" + current.id + " demande de lancement Spotify");
                    if (!spotify.launch()) finish("Impossible de demander le lancement de Spotify");
                }
                return;
            case UNIQUE:
                break;
            default:
                throw new IllegalStateException();
        }

        if (!snapshot.token.equals(linked)) {
            spotify.observe(snapshot.token);
            linked = snapshot.token;
            log.accept("#" + current.id + " session liée " + linked);
        }
        current.target = linked;
        // Re-read after callback registration so a change during subscription is not missed.
        PlaybackState ready = spotify.activeState(current.target);
        if (ready == null) {
            unlink();
            finish("La session Spotify a disparu");
            return;
        }
        publish.accept(ready);
        if (!ready.accepts(current.command)) return;

        current.sent = true;
        boolean preexisting = ready.confirms(current.command);
        spotify.send(current.target, current.command);
        log.accept("#" + current.id + " " + current.command + " envoyé ; exécution à observer"
                + (preexisting ? ", état déjà conforme avant l’envoi" : ""));
        if (preexisting) {
            finish(null);
        } else {
            arm(current, confirmationTimeout, "État demandé non observé dans le délai");
            PlaybackState after = spotify.activeState(current.target);
            if (after == null) {
                unlink();
                finish("La session Spotify a disparu");
            } else {
                publish.accept(after);
                if (after.confirms(current.command)) finish(null);
            }
        }
    }

    private void arm(Attempt current, long delay, String error) {
        current.cancel.run();
        current.cancel = scheduler.after(delay, () -> {
            if (attempt == current) finish(error);
        });
    }

    private void failedAccess(RuntimeException error) {
        log.accept("Accès ou commande Spotify impossible" + (error == null ? "" : " : " + error));
        boolean pending = attempt != null;
        stop();
        if (pending) result.accept("Accès ou commande Spotify impossible");
        else result.accept("Suivi de la session Spotify indisponible");
    }

    private void finish(String failure) {
        Attempt current = attempt;
        attempt = null;
        current.cancel.run();
        log.accept("#" + current.id + " fin : " + (failure == null ? "État demandé constaté" : failure));
        releaseIfIdle();
        result.accept(failure);
    }

    public void stop() {
        if (attempt != null) {
            log.accept("#" + attempt.id + " annulée");
            attempt.cancel.run();
            attempt = null;
        }
        unlink();
        releaseIfIdle();
    }

    private void unlink() {
        if (linked != null) {
            log.accept("Session déliée " + linked);
            linked = null;
            spotify.observe(null);
            publish.accept(PlaybackState.FALLBACK);
        }
    }

    private void releaseIfIdle() {
        if (attempt == null && linked == null && subscribed) {
            subscribed = false;
            spotify.unsubscribe();
        }
    }

    private static final class Attempt {
        final int id;
        MediaCommand command;
        String target;
        boolean sent;
        Runnable cancel = () -> {};

        Attempt(int id, MediaCommand command) {
            this.id = id;
            this.command = command;
        }
    }
}

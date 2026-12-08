package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.FailureReason;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.SessionSnapshot;
import java.util.function.Consumer;

public final class PlaybackRelay {
    private final Ports.SpotifyPort spotify;
    private final Ports.SchedulerPort scheduler;
    private final long sessionTimeout;
    private final long confirmationTimeout;
    private final Consumer<PlaybackState> publish;
    private final Consumer<FailureReason> result;
    private final Consumer<String> log;
    private Attempt attempt;
    private String linked;
    private boolean subscribed;
    private int generation;
    private int sequence;

    public PlaybackRelay(Ports.SpotifyPort spotify, Ports.SchedulerPort scheduler, long sessionTimeout,
                         long confirmationTimeout, Consumer<PlaybackState> publish,
                         Consumer<FailureReason> result, Consumer<String> log) {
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
            arm(current, sessionTimeout, FailureReason.SESSION_TIMEOUT);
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
                if (lostTarget) finish(FailureReason.LOST);
            } else if (state != null) {
                publish.accept(linked.equals(snapshot.token) ? state : state.withoutSkipActions());
            }

            Attempt current = attempt;
            if (current != null) {
                if (current.sent) {
                    if (state != null && state.confirms(current.command)) finish(null);
                } else if (current.command.isSkip()) {
                    evaluateSkip(current, snapshot);
                } else {
                    evaluate(current, snapshot, initial);
                }
            }
            releaseIfIdle();
        } catch (RuntimeException error) {
            failedAccess(error);
        }
    }

    private void evaluateSkip(Attempt current, SessionSnapshot snapshot) {
        if (snapshot.result == SessionSnapshot.Result.AMBIGUOUS) {
            finish(FailureReason.AMBIGUOUS);
            return;
        }
        if (current.target != null && !current.target.equals(snapshot.token)) {
            finish(FailureReason.LOST);
            return;
        }
        if (snapshot.result == SessionSnapshot.Result.ABSENT) {
            finishSkip("ignorée : aucune session Spotify");
            return;
        }
        if (current.target == null) {
            current.target = snapshot.token;
            if (linked == null) spotify.observe(current.target);
        }
        PlaybackState ready = spotify.activeState(current.target);
        if (ready == null) {
            finish(FailureReason.LOST);
            return;
        }
        if (!ready.isStable()) return;
        if (!ready.accepts(current.command)) {
            finishSkip("ignorée : action non disponible");
            return;
        }
        try {
            spotify.send(current.target, current.command);
        } catch (RuntimeException error) {
            log.accept("Commande Spotify : " + error);
            finish(FailureReason.SEND);
            return;
        }
        finishSkip("envoyée ; résultat laissé à Spotify");
    }

    private void finishSkip(String outcome) {
        Attempt current = attempt;
        attempt = null;
        current.cancel.run();
        log.accept("#" + current.id + " " + current.command + " " + outcome);
        releaseIfIdle();
    }

    private void evaluate(Attempt current, SessionSnapshot snapshot, boolean initial) {
        switch (snapshot.result) {
            case AMBIGUOUS:
                finish(FailureReason.AMBIGUOUS);
                return;
            case ABSENT:
                if (initial) {
                    if (current.command == MediaCommand.PAUSE) {
                        current.command = MediaCommand.PLAY;
                        log.accept("#" + current.id + " Pause → Play : absence de session confirmée");
                    }
                    log.accept("#" + current.id + " demande de lancement Spotify");
                    try {
                        if (spotify.launch()) log.accept("#" + current.id + " startActivity retourné");
                        else finish(FailureReason.LAUNCH);
                    } catch (RuntimeException error) {
                        log.accept("Lancement Spotify : " + error);
                        finish(FailureReason.LAUNCH);
                    }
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
            finish(FailureReason.LOST);
            return;
        }
        publish.accept(ready);
        if (!ready.accepts(current.command)) return;

        current.sent = true;
        boolean preexisting = ready.confirms(current.command);
        try {
            spotify.send(current.target, current.command);
        } catch (RuntimeException error) {
            log.accept("Commande Spotify : " + error);
            finish(FailureReason.SEND);
            return;
        }
        log.accept("#" + current.id + " " + current.command + " envoyé ; exécution à observer"
                + (preexisting ? ", état déjà conforme avant l’envoi" : ""));
        if (preexisting) {
            finish(null);
        } else {
            arm(current, confirmationTimeout, FailureReason.CONFIRMATION_TIMEOUT);
            PlaybackState after = spotify.activeState(current.target);
            if (after == null) {
                unlink();
                finish(FailureReason.LOST);
            } else {
                publish.accept(after);
                if (after.confirms(current.command)) finish(null);
            }
        }
    }

    private void arm(Attempt current, long delay, FailureReason error) {
        current.cancel.run();
        current.cancel = scheduler.after(delay, () -> {
            if (attempt == current) finish(error);
        });
    }

    private void failedAccess(RuntimeException error) {
        log.accept("Accès ou commande Spotify impossible" + (error == null ? "" : " : " + error));
        stop();
        result.accept(FailureReason.ACCESS);
    }

    private void finish(FailureReason failure) {
        Attempt current = attempt;
        attempt = null;
        current.cancel.run();
        log.accept("#" + current.id + " fin : " + (failure == null ? "État demandé constaté" : failure.message));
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

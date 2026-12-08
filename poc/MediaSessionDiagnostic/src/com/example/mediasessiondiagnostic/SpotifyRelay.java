package com.example.mediasessiondiagnostic;

import android.content.Context;
import android.content.ComponentName;
import android.content.Intent;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Main-thread relay, with a command lifetime independent from the observed session. */
final class SpotifyRelay {
    private static final String SPOTIFY = "com.spotify.music";
    private static final long SESSION_TIMEOUT_MS = 15_000;
    private static final long CONFIRMATION_TIMEOUT_MS = 10_000;
    private static final long RELAY_ACTIONS = PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE;

    enum Command {
        PLAY(PlaybackState.ACTION_PLAY, PlaybackState.STATE_PLAYING, "PLAYING"),
        PAUSE(PlaybackState.ACTION_PAUSE, PlaybackState.STATE_PAUSED, "PAUSED");

        final long action;
        final int expectedState;
        final String expectedName;

        Command(long action, int expectedState, String expectedName) {
            this.action = action;
            this.expectedState = expectedState;
            this.expectedName = expectedName;
        }
    }

    private final Context context;
    private final Consumer<String> journal;
    private final Consumer<PlaybackState> publish;
    private final MediaSessionManager manager;
    private final ComponentName accessService;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<MediaSession.Token, Candidate> candidates = new HashMap<>();
    private final Set<MediaSession.Token> destroyed = new HashSet<>();

    private MediaSessionManager.OnActiveSessionsChangedListener listener;
    private Candidate linked;
    private Attempt attempt;
    private int sequence;

    SpotifyRelay(Context context, Consumer<String> journal, Consumer<PlaybackState> publish) {
        this.context = context.getApplicationContext();
        this.journal = journal;
        this.publish = publish;

        manager = context.getSystemService(MediaSessionManager.class);
        accessService = new ComponentName(context, SessionAccessService.class);
    }

    void request(Command command) {
        int id = ++sequence;
        if (attempt != null) {
            log("#" + id + " " + command + " refusé ; tentative #" + attempt.id + " en cours");
            return;
        }
        attempt = new Attempt(id, command);
        attempt.log("début " + command);
        try {
            subscribe();
            handler.postDelayed(attempt.timeout, SESSION_TIMEOUT_MS);
            refresh(true);
        } catch (RuntimeException error) {
            stop("échec d’abonnement : " + error);
        }
    }

    private void subscribe() {
        if (listener == null) {
            listener = new MediaSessionManager.OnActiveSessionsChangedListener() {
                @Override public void onActiveSessionsChanged(List<MediaController> ignored) {
                    if (listener == this) {
                        refresh(false);
                    }
                }
            };
            manager.addOnActiveSessionsChangedListener(listener, accessService, handler);
        }
    }

    private void refresh(boolean initial) {
        try {
            Map<MediaSession.Token, MediaController> active = new HashMap<>();
            for (MediaController controller : manager.getActiveSessions(accessService)) {
                MediaSession.Token token = controller.getSessionToken();
                if (SPOTIFY.equals(controller.getPackageName()) && !destroyed.contains(token)) {
                    active.put(token, controller);
                }
            }
            if (linked != null && !active.containsKey(linked.token)) {
                unlink("session disparue ou remplacée");
            }
            if (attempt != null && attempt.target != null && !active.containsKey(attempt.target.token)) {
                finish("cible disparue ; aucun rejeu");
            }

            if (attempt != null) {
                for (MediaController controller : active.values()) {
                    MediaSession.Token token = controller.getSessionToken();
                    if (!candidates.containsKey(token)) {
                        Candidate candidate = new Candidate(controller);
                        candidates.put(token, candidate);
                        controller.registerCallback(candidate, handler);
                    }
                }
            }
            prune(active);

            if (linked != null) {
                linked.publishState(linked.controller.getPlaybackState());
            }
            if (attempt != null) {
                evaluate(active, initial);
            }
            releaseIfIdle();
        } catch (RuntimeException error) {
            stop("échec de lecture ou de commande : " + error);
        }
    }

    private void evaluate(Map<MediaSession.Token, MediaController> active, boolean initial) {
        Attempt current = attempt;
        if (current.sent) {
            PlaybackState state = current.target.controller.getPlaybackState();
            if (state != null && state.getState() == current.command.expectedState) {
                finish(current.command.expectedName + " observé après envoi ; causalité à vérifier");
            }
            return;
        }

        if (active.size() != 1) {
            current.snapshot(active.isEmpty() ? "aucune session Spotify"
                    : "ambiguïté : " + active.size() + " sessions Spotify");
            if (initial && active.isEmpty() && current.command == Command.PAUSE) {
                current.command = Command.PLAY;
                current.log("conversion PAUSE -> PLAY : aucune session Spotify active dans la lecture initiale");
            }
            if (initial && active.isEmpty()) {
                launch(current);
            }
            return;
        }

        Candidate candidate = candidates.get(active.keySet().iterator().next());
        current.target = candidate;
        PlaybackState state = candidate.controller.getPlaybackState();
        boolean ready = isReady(state, current.command);
        current.snapshot(candidate.id() + " " + describe(state) + " exploitable=" + ready);
        if (linked != candidate) {
            linked = candidate;
            linked.lastPublished = null;
            log("liaison " + linked.id());
        }
        linked.publishState(state);
        if (!ready) {
            if (initial && current.command == Command.PLAY) {
                launch(current);
            }
            return;
        }
        boolean preexisting = state.getState() == current.command.expectedState;
        if (preexisting) {
            current.log(current.command.expectedName + " observé avant envoi");
        }
        current.sent = true;
        handler.removeCallbacks(current.timeout);
        current.log("appel " + current.command + " " + candidate.id());
        MediaController.TransportControls controls = candidate.controller.getTransportControls();
        if (current.command == Command.PLAY) {
            controls.play();
        } else {
            controls.pause();
        }
        current.log(current.command + " envoyé ; retour de l’API sans confirmation d’exécution");
        if (preexisting) {
            finish(current.command.expectedName + " préexistant ; aucune transition attribuable");
        } else {
            handler.postDelayed(current.timeout, CONFIRMATION_TIMEOUT_MS);
            PlaybackState after = candidate.controller.getPlaybackState();
            candidate.publishState(after);
            if (after != null && after.getState() == current.command.expectedState) {
                finish(current.command.expectedName + " observé après envoi ; causalité à vérifier");
            }
        }
    }

    private static boolean isReady(PlaybackState state, Command command) {
        if (state == null || (state.getActions() & command.action) == 0) {
            return false;
        }
        switch (state.getState()) {
            case PlaybackState.STATE_PLAYING:
            case PlaybackState.STATE_PAUSED:
            case PlaybackState.STATE_STOPPED:
                return true;
            default:
                return false;
        }
    }

    private void launch(Attempt current) {
        Intent launch = context.getPackageManager().getLaunchIntentForPackage(SPOTIFY);
        if (launch == null) {
            finish("Intent de lancement Spotify indisponible");
            return;
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        current.log("demande de lancement Spotify ; SYSTEM_ALERT_WINDOW="
                + (Settings.canDrawOverlays(context) ? "accordée" : "non accordée"));
        try {
            context.startActivity(launch);
            current.log("startActivity retourné ; ouverture effective à vérifier");
        } catch (RuntimeException error) {
            finish("échec de lancement : " + error);
        }
    }

    private void finish(String reason) {
        Attempt current = attempt;
        attempt = null;
        handler.removeCallbacks(current.timeout);
        current.log("fin : " + reason);
    }

    void stop(String reason) {
        if (attempt != null) {
            finish("annulation : " + reason);
        }
        if (linked != null) {
            unlink(reason);
        }
        releaseIfIdle();
    }

    private void unlink(String reason) {
        log("fin de liaison " + linked.id() + " : " + reason);
        linked = null;
        publish.accept(null);
    }

    private void prune(Map<MediaSession.Token, MediaController> active) {
        Iterator<Candidate> iterator = candidates.values().iterator();
        while (iterator.hasNext()) {
            Candidate candidate = iterator.next();
            if (!active.containsKey(candidate.token) || (attempt == null && linked != candidate)) {
                iterator.remove();
                candidate.detach();
            }
        }
    }

    private void releaseIfIdle() {
        if (attempt != null) {
            return;
        }
        candidates.values().removeIf(candidate -> {
            if (candidate == linked) {
                return false;
            }
            candidate.detach();
            return true;
        });
        if (linked != null || listener == null) {
            return;
        }
        MediaSessionManager.OnActiveSessionsChangedListener previous = listener;
        listener = null;
        destroyed.clear();
        try {
            manager.removeOnActiveSessionsChangedListener(previous);
        } catch (RuntimeException error) {
            log("retrait du listener : " + error);
        }
    }

    private void log(String message) {
        journal.accept("SPOTIFY " + message);
    }

    private static String describe(PlaybackState state) {
        return state == null ? "état=indisponible"
                : "état=" + state.getState() + " actions=0x" + Long.toHexString(state.getActions());
    }

    private final class Attempt {
        final int id;
        Command command;
        Candidate target;
        boolean sent;
        String lastSnapshot;
        final Runnable timeout = () -> {
            if (attempt == this) {
                finish(sent ? command.expectedName + " non confirmé dans le délai" : "délai session expiré");
                releaseIfIdle();
            }
        };

        Attempt(int id, Command command) {
            this.id = id;
            this.command = command;
        }

        void log(String message) {
            SpotifyRelay.this.log("#" + id + " " + message);
        }

        void snapshot(String value) {
            if (!value.equals(lastSnapshot)) {
                lastSnapshot = value;
                log(value);
            }
        }
    }

    private final class Candidate extends MediaController.Callback {
        final MediaController controller;
        final MediaSession.Token token;
        String lastPublished;

        Candidate(MediaController controller) {
            this.controller = controller;
            token = controller.getSessionToken();
        }

        String id() {
            return "token@" + Integer.toHexString(token.hashCode());
        }

        void publishState(PlaybackState state) {
            int value = state == null ? PlaybackState.STATE_NONE : state.getState();
            long actions = state == null ? 0 : state.getActions() & RELAY_ACTIONS;
            long time = state == null ? 0 : state.getLastPositionUpdateTime();
            long position = time == 0 ? PlaybackState.PLAYBACK_POSITION_UNKNOWN : state.getPosition();
            float speed = state == null || !Float.isFinite(state.getPlaybackSpeed())
                    ? 0 : state.getPlaybackSpeed();
            if (value == PlaybackState.STATE_PAUSED || value == PlaybackState.STATE_STOPPED) {
                speed = 0;
            }
            String description = describe(state) + " => publié état=" + value
                    + " actions=0x" + Long.toHexString(actions);
            String key = description + "/" + position + "/" + speed + "/" + time;
            if (!key.equals(lastPublished)) {
                publish.accept(new PlaybackState.Builder().setActions(actions)
                        .setState(value, position, speed, time).build());
                log(id() + " " + description);
                lastPublished = key;
            }
        }

        @Override public void onPlaybackStateChanged(PlaybackState state) {
            if (candidates.get(token) == this) {
                refresh(false);
            }
        }

        @Override public void onSessionDestroyed() {
            if (candidates.get(token) == this) {
                destroyed.add(token);
                refresh(false);
            }
        }

        void detach() {
            try {
                controller.unregisterCallback(this);
            } catch (RuntimeException error) {
                log("retrait du callback " + id() + " : " + error);
            }
        }
    }
}

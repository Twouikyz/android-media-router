package com.androidmediarouter.app.infra;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.androidmediarouter.app.application.Ports;
import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.SessionSnapshot;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SpotifyAdapter implements Ports.SpotifyPort {
    static final String PACKAGE = "com.spotify.music";
    private final Context context;
    private final MediaSessionManager manager;
    private final ComponentName listenerComponent;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<MediaSession.Token, String> ids = new HashMap<>();
    private final Map<String, MediaController> active = new HashMap<>();
    private final Set<MediaSession.Token> destroyed = new HashSet<>();
    private MediaSessionManager.OnActiveSessionsChangedListener listener;
    private Runnable changed;
    private MediaController observed;
    private MediaController.Callback callback;
    private long sequence;

    public SpotifyAdapter(Context context) {
        this.context = context;
        manager = context.getSystemService(MediaSessionManager.class);
        listenerComponent = new ComponentName(context, SessionAccessService.class);
    }

    @Override public void subscribe(Runnable changed) {
        this.changed = changed;
        listener = new MediaSessionManager.OnActiveSessionsChangedListener() {
            @Override public void onActiveSessionsChanged(List<MediaController> ignored) {
                if (listener == this) changed.run();
            }
        };
        manager.addOnActiveSessionsChangedListener(listener, listenerComponent, handler);
    }

    @Override public SessionSnapshot snapshot() {
        try {
            active.clear();
            Set<MediaSession.Token> present = new HashSet<>();
            for (MediaController controller : manager.getActiveSessions(listenerComponent)) {
                if (!PACKAGE.equals(controller.getPackageName())) continue;
                MediaSession.Token token = controller.getSessionToken();
                present.add(token);
                if (destroyed.contains(token)) continue;
                String id = ids.computeIfAbsent(token, ignored -> "spotify-" + ++sequence);
                active.put(id, controller);
            }
            ids.keySet().retainAll(present);
            destroyed.retainAll(present);
            if (active.isEmpty()) return SessionSnapshot.of(SessionSnapshot.Result.ABSENT);
            if (active.size() > 1) return SessionSnapshot.of(SessionSnapshot.Result.AMBIGUOUS);
            String token = active.keySet().iterator().next();
            return SessionSnapshot.unique(token, activeState(token));
        } catch (SecurityException error) {
            return SessionSnapshot.of(SessionSnapshot.Result.FAILED);
        }
    }

    @Override public PlaybackState activeState(String token) {
        MediaController controller = active.get(token);
        return controller == null ? null : AndroidPlayback.read(controller.getPlaybackState());
    }

    @Override public void observe(String token) {
        MediaController previous = observed;
        MediaController.Callback previousCallback = callback;
        observed = null;
        callback = null;
        if (previous != null) {
            try {
                previous.unregisterCallback(previousCallback);
            } catch (RuntimeException error) {
                Log.w("MediaRouter", "Retrait du callback Spotify", error);
            }
        }
        if (token == null) return;
        MediaController controller = active.get(token);
        observed = controller;
        callback = new MediaController.Callback() {
            @Override public void onPlaybackStateChanged(android.media.session.PlaybackState ignored) {
                if (callback == this) changed.run();
            }

            @Override public void onSessionDestroyed() {
                if (callback == this) {
                    destroyed.add(controller.getSessionToken());
                    changed.run();
                }
            }
        };
        controller.registerCallback(callback, handler);
    }

    @Override public void unsubscribe() {
        MediaSessionManager.OnActiveSessionsChangedListener previous = listener;
        listener = null;
        changed = null;
        try {
            observe(null);
        } finally {
            active.clear();
            ids.clear();
            destroyed.clear();
            if (previous != null) {
                try {
                    manager.removeOnActiveSessionsChangedListener(previous);
                } catch (RuntimeException error) {
                    Log.w("MediaRouter", "Retrait du listener de sessions", error);
                }
            }
        }
    }

    @Override public boolean launch() {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(PACKAGE);
        if (intent == null) return false;
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        return true;
    }

    @Override public void send(String token, MediaCommand command) {
        MediaController.TransportControls controls = active.get(token).getTransportControls();
        switch (command) {
            case PLAY: controls.play(); break;
            case PAUSE: controls.pause(); break;
            case NEXT: controls.skipToNext(); break;
            case PREVIOUS: controls.skipToPrevious(); break;
            default: throw new AssertionError(command);
        }
    }
}

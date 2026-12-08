package com.androidmediarouter.app.infra;

import android.content.ComponentName;
import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.os.Handler;
import com.androidmediarouter.app.application.MetadataTracker;
import com.androidmediarouter.app.model.TrackMetadata;

public final class SpotifyMetadataSource implements MetadataTracker.Source {
    private final Context context;
    private final ComponentName access;
    private final Handler handler;

    public SpotifyMetadataSource(Context context, Handler handler) {
        this.context = context;
        access = new ComponentName(context, SessionAccessService.class);
        this.handler = handler;
    }

    @Override public Runnable subscribe(Runnable sessionsChanged) {
        MediaSessionManager manager = context.getSystemService(MediaSessionManager.class);
        MediaSessionManager.OnActiveSessionsChangedListener listener = ignored -> sessionsChanged.run();
        manager.addOnActiveSessionsChangedListener(listener, access, handler);
        return () -> manager.removeOnActiveSessionsChangedListener(listener);
    }

    @Override public MetadataTracker.Session uniqueSession() {
        MediaController spotify = null;
        for (MediaController candidate : context.getSystemService(MediaSessionManager.class).getActiveSessions(access)) {
            if (!SpotifyAdapter.PACKAGE.equals(candidate.getPackageName())) continue;
            if (spotify != null && !spotify.getSessionToken().equals(candidate.getSessionToken())) return null;
            spotify = candidate;
        }
        return spotify == null ? null : new Session(spotify);
    }

    private final class Session implements MetadataTracker.Session {
        private final MediaController controller;

        Session(MediaController controller) { this.controller = controller; }

        @Override public Object token() { return controller.getSessionToken(); }

        @Override public TrackMetadata read() {
            MediaMetadata metadata = controller.getMetadata();
            if (metadata == null) return null;
            long durationMs = metadata.containsKey(MediaMetadata.METADATA_KEY_DURATION)
                    ? metadata.getLong(MediaMetadata.METADATA_KEY_DURATION) : 0;
            return new TrackMetadata(
                    metadata.getString(MediaMetadata.METADATA_KEY_TITLE),
                    metadata.getString(MediaMetadata.METADATA_KEY_ARTIST),
                    durationMs);
        }

        @Override public Runnable subscribe(Runnable metadataChanged, Runnable destroyed) {
            MediaController.Callback callback = new MediaController.Callback() {
                @Override public void onMetadataChanged(MediaMetadata ignored) { metadataChanged.run(); }

                @Override public void onSessionDestroyed() { destroyed.run(); }
            };
            controller.registerCallback(callback, handler);
            return () -> controller.unregisterCallback(callback);
        }
    }
}

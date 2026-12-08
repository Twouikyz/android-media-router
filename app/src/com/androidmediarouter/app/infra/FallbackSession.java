package com.androidmediarouter.app.infra;

import android.content.Context;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import com.androidmediarouter.app.application.Ports;
import com.androidmediarouter.app.model.PlaybackState;
import java.util.function.Function;

public final class FallbackSession implements Ports.FallbackSessionPort {
    private final Context context;
    private final Function<MediaSession, MediaSession.Callback> callbacks;
    private MediaSession session;
    private android.media.session.PlaybackState lastPublished;

    public FallbackSession(Context context, Function<MediaSession, MediaSession.Callback> callbacks) {
        this.context = context;
        this.callbacks = callbacks;
    }

    @Override public void activate() {
        session = new MediaSession(context, "MediaRouter");
        try {
            session.setCallback(callbacks.apply(session));
            session.setMetadata(new MediaMetadata.Builder()
                    .putString(MediaMetadata.METADATA_KEY_TITLE, "Android Media Router").build());
            publish(PlaybackState.FALLBACK);
            session.setActive(true);
        } catch (RuntimeException error) {
            release();
            throw error;
        }
    }

    public boolean owns(MediaSession candidate) { return session == candidate; }

    @Override public void publish(PlaybackState state) {
        if (session == null) return;
        android.media.session.PlaybackState next = AndroidPlayback.write(state);
        if (lastPublished != null && sameState(lastPublished, next)) return;
        session.setPlaybackState(next);
        lastPublished = next;
        android.util.Log.i("MediaRouter", "État publié=" + next.getState() + " actions=" + next.getActions());
    }

    private static boolean sameState(android.media.session.PlaybackState a, android.media.session.PlaybackState b) {
        return a.getState() == b.getState() && a.getActions() == b.getActions()
                && a.getPosition() == b.getPosition() && a.getPlaybackSpeed() == b.getPlaybackSpeed()
                && a.getLastPositionUpdateTime() == b.getLastPositionUpdateTime();
    }

    @Override public void release() {
        MediaSession previous = session;
        session = null;
        lastPublished = null;
        if (previous != null) {
            try {
                previous.setCallback(null);
                previous.setActive(false);
            } finally {
                previous.release();
            }
        }
    }
}

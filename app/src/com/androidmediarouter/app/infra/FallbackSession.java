package com.androidmediarouter.app.infra;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.util.Log;
import com.androidmediarouter.app.application.Ports;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.TrackMetadata;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;
import java.util.function.Function;

public final class FallbackSession implements Ports.FallbackSessionPort {
    private final Context context;
    private final Function<MediaSession, MediaSession.Callback> callbacks;
    private final Consumer<Boolean> metadataLifecycle;
    private final OptionalDisplayIcon<Bitmap> displayIcon;
    private MediaSession session;
    private android.media.session.PlaybackState lastPublished;

    public FallbackSession(Context context, Function<MediaSession, MediaSession.Callback> callbacks,
                           Consumer<Boolean> metadataLifecycle) {
        this.context = context;
        this.callbacks = callbacks;
        this.metadataLifecycle = metadataLifecycle;
        displayIcon = new OptionalDisplayIcon<>(this::loadDisplayIcon, message -> Log.w("MediaRouter", message));
    }

    @Override public void activate() {
        session = new MediaSession(context, "MediaRouter");
        try {
            session.setCallback(callbacks.apply(session));
            try {
                publishWithDisplayIcon(new MediaMetadata.Builder()
                        .putString(MediaMetadata.METADATA_KEY_TITLE,
                                context.getApplicationInfo().loadLabel(context.getPackageManager()).toString())
                        .build());
            } catch (RuntimeException error) {
                Log.w("MediaRouter", "Publication du libellé de secours indisponible");
            }
            publish(PlaybackState.FALLBACK);
            session.setActive(true);
        } catch (RuntimeException error) {
            release();
            throw error;
        }
        notifyMetadata(true);
    }

    public boolean owns(MediaSession candidate) { return session == candidate; }

    public void publishMetadata(TrackMetadata track) {
        if (session == null) return;
        MediaMetadata.Builder metadata = new MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, track.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, track.artist);
        track.durationMs.ifPresent(duration -> metadata.putLong(MediaMetadata.METADATA_KEY_DURATION, duration));
        publishWithDisplayIcon(metadata.build());
    }

    private Bitmap loadDisplayIcon() throws IOException {
        try (InputStream stream = context.getAssets().open("prototype005v1_display.png")) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.ARGB_8888;
            return BitmapFactory.decodeStream(stream, null, options);
        }
    }

    private void publishWithDisplayIcon(MediaMetadata base) {
        displayIcon.publish(base, (metadata, bitmap) -> new MediaMetadata.Builder(metadata)
                .putBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON, bitmap)
                .build(), session::setMetadata);
    }

    private void notifyMetadata(boolean enabled) {
        try {
            metadataLifecycle.accept(enabled);
        } catch (RuntimeException error) {
            Log.w("MediaRouter", "Transition du suivi des métadonnées indisponible");
        }
    }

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
            notifyMetadata(false);
            try {
                previous.setCallback(null);
                previous.setActive(false);
            } finally {
                previous.release();
            }
        }
    }
}

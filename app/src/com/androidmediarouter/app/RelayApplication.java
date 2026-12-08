package com.androidmediarouter.app;

import android.app.Application;
import android.content.Intent;
import android.media.session.MediaSession;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.androidmediarouter.app.application.MetadataCache;
import com.androidmediarouter.app.application.MetadataTracker;
import com.androidmediarouter.app.application.RelayService;
import com.androidmediarouter.app.exposition.MediaCommandCallback;
import com.androidmediarouter.app.infra.ActivationStore;
import com.androidmediarouter.app.infra.AndroidEnvironment;
import com.androidmediarouter.app.infra.AndroidScheduler;
import com.androidmediarouter.app.infra.FallbackSession;
import com.androidmediarouter.app.infra.MetadataCacheFile;
import com.androidmediarouter.app.infra.SessionAccessService;
import com.androidmediarouter.app.infra.SpotifyAdapter;
import com.androidmediarouter.app.infra.SpotifyMetadataSource;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.concurrent.Executors;

public final class RelayApplication extends Application {
    private RelayService relay;
    private FallbackSession fallback;
    private MetadataTracker metadata;
    private AndroidEnvironment environment;
    private SessionAccessService connected;

    @Override public void onCreate() {
        super.onCreate();
        Properties settings = new Properties();
        try (InputStream input = getAssets().open("application.properties")) {
            settings.load(input);
        } catch (IOException error) {
            throw new IllegalStateException("Configuration technique application.properties illisible", error);
        }

        environment = new AndroidEnvironment(this);
        fallback = new FallbackSession(this, this::callback, enabled -> metadata.setEnabled(enabled));
        Handler metadataEvents = new Handler(Looper.getMainLooper());
        MetadataCache cache = new MetadataCache(
                new MetadataCacheFile(() -> getNoBackupFilesDir().toPath().resolve("spotify-track.bin")),
                Executors.newSingleThreadExecutor(), task -> metadataEvents.post(task),
                message -> Log.w("MediaRouter", message));
        metadata = new MetadataTracker(new SpotifyMetadataSource(this, metadataEvents),
                fallback::publishMetadata, message -> Log.w("MediaRouter", message),
                task -> metadataEvents.post(task), cache);
        relay = new RelayService(environment, new ActivationStore(this), fallback,
                new SpotifyAdapter(this), new AndroidScheduler(), timeout(settings, "spotify.session.timeout.ms"),
                timeout(settings, "spotify.playback.confirmation.timeout.ms"),
                message -> Log.i("MediaRouter", message));
    }

    private MediaCommandCallback callback(MediaSession session) {
        return new MediaCommandCallback(session, relay, () -> fallback.owns(session));
    }

    private static int timeout(Properties settings, String key) {
        String value = settings.getProperty(key, "").trim();
        try {
            int milliseconds = Integer.parseInt(value);
            if (milliseconds > 0) return milliseconds;
        } catch (NumberFormatException ignored) {
            // La propriété est signalée ci-dessous.
        }
        throw new IllegalStateException("Délai technique invalide : " + key);
    }

    public RelayService relay() { return relay; }

    public Intent notificationSettings() { return environment.notificationSettings(); }

    public Intent overlaySettings() { return environment.overlaySettings(); }

    public void connected(SessionAccessService service) {
        if (connected == service) return;
        if (connected != null) relay.connectionChanged(false);
        connected = service;
        relay.connectionChanged(true);
    }

    public void disconnected(SessionAccessService service) {
        if (connected == service) {
            connected = null;
            relay.connectionChanged(false);
        }
    }
}

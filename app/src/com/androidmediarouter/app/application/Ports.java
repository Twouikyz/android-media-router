package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.PlaybackState;
import com.androidmediarouter.app.model.SessionSnapshot;
import java.util.function.Consumer;

public final class Ports {
    private Ports() {}

    public interface SpotifyPort {
        void subscribe(Runnable changed);
        SessionSnapshot snapshot();
        PlaybackState activeState(String token);
        void observe(String token);
        void unsubscribe();
        boolean launch();
        void send(String token, MediaCommand command);
    }

    public interface FallbackSessionPort {
        void activate();
        void publish(PlaybackState state);
        void release();
    }

    public interface EnvironmentPort {
        boolean spotifyInstalled();
        boolean notificationsGranted();
        boolean overlayGranted();
    }

    public interface ActivationStorePort {
        void load(Consumer<Boolean> loaded);
        void write(boolean value, Consumer<Boolean> saved);
    }

    public interface SchedulerPort {
        Runnable after(long milliseconds, Runnable task);
    }
}

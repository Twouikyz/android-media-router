package com.androidmediarouter.app.model;

public final class PlaybackState {
    public enum Phase { UNKNOWN, STOPPED, PAUSED, PLAYING, BUFFERING, CONNECTING }

    public static final PlaybackState FALLBACK = new PlaybackState(Phase.PAUSED, true, false, -1, 0, 0);
    public static final PlaybackState UNKNOWN = new PlaybackState(Phase.UNKNOWN, false, false, -1, 0, 0);

    public final Phase phase;
    public final boolean play;
    public final boolean pause;
    public final long position;
    public final float speed;
    public final long updatedAt;

    public PlaybackState(Phase phase, boolean play, boolean pause, long position, float speed, long updatedAt) {
        this.phase = phase;
        this.play = play;
        this.pause = pause;
        this.position = position;
        this.speed = speed;
        this.updatedAt = updatedAt;
    }

    public boolean accepts(MediaCommand command) {
        return (phase == Phase.PLAYING || phase == Phase.PAUSED || phase == Phase.STOPPED)
                && (command == MediaCommand.PLAY ? play : pause);
    }

    public boolean confirms(MediaCommand command) {
        return phase == (command == MediaCommand.PLAY ? Phase.PLAYING : Phase.PAUSED);
    }
}

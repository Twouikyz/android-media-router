package com.androidmediarouter.app.model;

public final class PlaybackState {
    public enum Phase { UNKNOWN, STOPPED, PAUSED, PLAYING, BUFFERING, CONNECTING }

    public static final PlaybackState FALLBACK = new PlaybackState(Phase.PAUSED, true, false, -1, 0, 0);
    public static final PlaybackState UNKNOWN = new PlaybackState(Phase.UNKNOWN, false, false, -1, 0, 0);

    public final Phase phase;
    public final boolean play;
    public final boolean pause;
    public final boolean next;
    public final boolean previous;
    public final long position;
    public final float speed;
    public final long updatedAt;

    public PlaybackState(Phase phase, boolean play, boolean pause, long position, float speed, long updatedAt) {
        this(phase, play, pause, false, false, position, speed, updatedAt);
    }

    public PlaybackState(Phase phase, boolean play, boolean pause, boolean next, boolean previous,
                         long position, float speed, long updatedAt) {
        this.phase = phase;
        this.play = play;
        this.pause = pause;
        this.next = next;
        this.previous = previous;
        this.position = position;
        this.speed = speed;
        this.updatedAt = updatedAt;
    }

    public boolean accepts(MediaCommand command) {
        if (!isStable()) return false;
        switch (command) {
            case PLAY: return play;
            case PAUSE: return pause;
            case NEXT: return next;
            case PREVIOUS: return previous;
            default: throw new AssertionError(command);
        }
    }

    public boolean isStable() {
        return phase == Phase.PLAYING || phase == Phase.PAUSED || phase == Phase.STOPPED;
    }

    public PlaybackState withoutSkipActions() {
        if (!next && !previous) return this;
        return new PlaybackState(phase, play, pause, position, speed, updatedAt);
    }

    public boolean confirms(MediaCommand command) {
        return command == MediaCommand.PLAY && phase == Phase.PLAYING
                || command == MediaCommand.PAUSE && phase == Phase.PAUSED;
    }
}

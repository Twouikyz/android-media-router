package com.androidmediarouter.app.model;

public final class SessionSnapshot {
    public enum Result { ABSENT, UNIQUE, AMBIGUOUS, FAILED }
    public final Result result;
    public final String token;
    public final PlaybackState state;

    private SessionSnapshot(Result result, String token, PlaybackState state) {
        this.result = result;
        this.token = token;
        this.state = state;
    }

    public static SessionSnapshot unique(String token, PlaybackState state) {
        return new SessionSnapshot(Result.UNIQUE, token, state);
    }

    public static SessionSnapshot of(Result result) {
        if (result == Result.UNIQUE) throw new IllegalArgumentException("La session unique exige un token");
        return new SessionSnapshot(result, null, null);
    }
}

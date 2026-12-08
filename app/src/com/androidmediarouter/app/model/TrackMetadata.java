package com.androidmediarouter.app.model;

import java.util.Objects;
import java.util.OptionalLong;

public final class TrackMetadata {
    public final String title;
    public final String artist;
    public final OptionalLong durationMs;

    public TrackMetadata(String title, String artist) {
        this(title, artist, 0);
    }

    public TrackMetadata(String title, String artist, long durationMs) {
        this.title = knownOr(title, "Titre inconnu");
        this.artist = knownOr(artist, "Artiste inconnu");
        this.durationMs = durationMs > 0 ? OptionalLong.of(durationMs) : OptionalLong.empty();
    }

    private static String knownOr(String value, String unknown) {
        return value == null || value.trim().isEmpty() ? unknown : value;
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof TrackMetadata)) return false;
        TrackMetadata track = (TrackMetadata) other;
        return title.equals(track.title) && artist.equals(track.artist) && durationMs.equals(track.durationMs);
    }

    @Override public int hashCode() { return Objects.hash(title, artist, durationMs); }
}

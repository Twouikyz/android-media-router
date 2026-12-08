package com.androidmediarouter.app.model;

import java.util.Objects;

public final class TrackMetadata {
    public final String title;
    public final String artist;

    public TrackMetadata(String title, String artist) {
        this.title = knownOr(title, "Titre inconnu");
        this.artist = knownOr(artist, "Artiste inconnu");
    }

    private static String knownOr(String value, String unknown) {
        return value == null || value.trim().isEmpty() ? unknown : value;
    }

    @Override public boolean equals(Object other) {
        if (!(other instanceof TrackMetadata)) return false;
        TrackMetadata track = (TrackMetadata) other;
        return title.equals(track.title) && artist.equals(track.artist);
    }

    @Override public int hashCode() { return Objects.hash(title, artist); }
}

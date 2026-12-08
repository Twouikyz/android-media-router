package com.androidmediarouter.app.model;

public final class RelayState {
    public enum Status { NORMAL, DISABLED, ERROR, UNAVAILABLE }

    public final Boolean intention;
    public final Status status;
    public final String reason;
    public final boolean spotify;
    public final boolean notifications;
    public final boolean overlay;
    public final boolean connected;
    public final boolean saving;

    public RelayState(Boolean intention, Status status, String reason, boolean spotify,
                      boolean notifications, boolean overlay, boolean connected, boolean saving) {
        this.intention = intention;
        this.status = status;
        this.reason = reason;
        this.spotify = spotify;
        this.notifications = notifications;
        this.overlay = overlay;
        this.connected = connected;
        this.saving = saving;
    }

    public boolean ready() { return spotify && notifications && overlay && connected; }
}

package com.androidmediarouter.app.model;

public enum FailureReason {
    ACCESS("Accès aux sessions Spotify impossible", RelayState.Status.ERROR),
    AMBIGUOUS("Plusieurs sessions Spotify actives", RelayState.Status.UNAVAILABLE),
    LOST("La session Spotify a disparu", RelayState.Status.UNAVAILABLE),
    LAUNCH("Impossible de demander le lancement de Spotify", RelayState.Status.ERROR),
    SEND("Impossible d’envoyer la commande à Spotify", RelayState.Status.ERROR),
    SESSION_TIMEOUT("Session Spotify non disponible dans le délai", RelayState.Status.UNAVAILABLE),
    CONFIRMATION_TIMEOUT("État demandé non observé dans le délai", RelayState.Status.UNAVAILABLE);

    public final String message;
    public final RelayState.Status status;

    FailureReason(String message, RelayState.Status status) {
        this.message = message;
        this.status = status;
    }
}

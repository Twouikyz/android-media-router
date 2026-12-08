package com.androidmediarouter.app.application;

import com.androidmediarouter.app.model.MediaCommand;
import com.androidmediarouter.app.model.FailureReason;
import com.androidmediarouter.app.model.RelayState;
import com.androidmediarouter.app.model.RelayState.Status;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class RelayService {
    private final Ports.EnvironmentPort environment;
    private final Ports.ActivationStorePort store;
    private final Ports.FallbackSessionPort fallback;
    private final PlaybackRelay relay;
    private final Consumer<String> log;
    private final List<Consumer<RelayState>> observers = new ArrayList<>();
    private Boolean intention;
    private boolean loaded;
    private boolean connected;
    private boolean active;
    private boolean saving;
    private boolean loading;
    private boolean reloadRequested;
    private String storageError;
    private FailureReason commandFailure;
    private RelayState state;

    public RelayService(Ports.EnvironmentPort environment, Ports.ActivationStorePort store,
                        Ports.FallbackSessionPort fallback, Ports.SpotifyPort spotify,
                        Ports.SchedulerPort scheduler, long sessionTimeout, long confirmationTimeout,
                        Consumer<String> log) {
        this.environment = environment;
        this.store = store;
        this.fallback = fallback;
        this.log = log;
        relay = new PlaybackRelay(spotify, scheduler, sessionTimeout, confirmationTimeout,
                fallback::publish, failure -> {
                    commandFailure = failure;
                    refresh();
                }, log);
        refresh();
        load();
    }

    private void load() {
        if (saving || loading) {
            reloadRequested = true;
            return;
        }
        loading = true;
        store.load(value -> {
            intention = value;
            loaded = true;
            loading = false;
            log.accept("Intention relue : " + value);
            refresh();
            reloadIfRequested();
        });
    }

    private void reloadIfRequested() {
        if (reloadRequested) {
            reloadRequested = false;
            load();
        }
    }

    public void connectionChanged(boolean connected) {
        this.connected = connected;
        if (connected) load();
        refresh();
    }

    public void observe(Consumer<RelayState> observer) {
        observers.add(observer);
        observer.accept(state);
    }

    public void unobserve(Consumer<RelayState> observer) { observers.remove(observer); }

    public void configure() {
        refresh();
        if (loaded && intention == null && state.ready() && !saving) save(true);
    }

    public void setEnabled(boolean enabled) {
        if (loaded && intention != null && intention != enabled && !saving) save(enabled);
    }

    private void save(boolean enabled) {
        saving = true;
        storageError = null;
        if (!enabled) deactivate();
        refresh();
        store.write(enabled, success -> {
            if (success) {
                intention = enabled;
                commandFailure = null;
            } else {
                storageError = "Impossible d’enregistrer le réglage";
            }
            saving = false;
            refresh();
            reloadIfRequested();
        });
    }

    public void command(MediaCommand command) {
        refresh();
        if (active && !saving && !loading) relay.request(command);
    }

    public void refresh() {
        boolean spotify = environment.spotifyInstalled();
        boolean notifications = environment.notificationsGranted();
        boolean overlay = environment.overlayGranted();
        boolean on = Boolean.TRUE.equals(intention);
        boolean ready = spotify && notifications && overlay && connected;
        if (!on || !ready) deactivate();

        Status status = Status.DISABLED;
        String reason = intention == null ? "Configuration initiale à terminer" : "Relais désactivé";
        if (on) {
            if (!spotify || !notifications || !overlay) {
                status = Status.ERROR;
                reason = !spotify ? "Spotify est absent" : !notifications
                        ? "Accès aux notifications manquant" : "Autorisation de superposition manquante";
            } else if (!connected || saving || loading) {
                status = Status.UNAVAILABLE;
                reason = !connected ? "Service d’accès aux sessions déconnecté" : "Réglage en cours de lecture ou d’écriture";
            } else {
                try {
                    if (!active) {
                        fallback.activate();
                        active = true;
                        log.accept("Session de secours active");
                    }
                    status = commandFailure == null ? Status.NORMAL : commandFailure.status;
                    reason = commandFailure == null ? "Relais opérationnel" : commandFailure.message;
                } catch (RuntimeException error) {
                    status = Status.ERROR;
                    reason = "Impossible d’activer la session de secours";
                    log.accept(reason + " : " + error);
                }
            }
        }
        if (storageError != null) {
            if (on && status == Status.NORMAL) status = Status.ERROR;
            reason += " • " + storageError;
        }
        state = new RelayState(intention, status, reason, spotify, notifications, overlay, connected,
                saving || loading || !loaded);
        for (Consumer<RelayState> observer : new ArrayList<>(observers)) observer.accept(state);
    }

    private void deactivate() {
        if (active) {
            active = false;
            try {
                relay.stop();
            } finally {
                fallback.release();
                log.accept("Session de secours libérée");
            }
        }
    }
}

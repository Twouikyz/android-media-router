package com.example.mediasessiondiagnostic;

import android.app.AppOpsManager;
import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.MediaMetadata;
import android.media.Rating;
import android.media.session.MediaSession;
import android.media.session.MediaSessionManager.RemoteUserInfo;
import android.media.session.PlaybackState;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.os.ResultReceiver;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.util.Log;
import android.view.KeyEvent;

import java.time.OffsetDateTime;
import java.util.ArrayDeque;
import java.util.LinkedHashSet;
import java.util.Set;

public final class SessionAccessService extends NotificationListenerService {
    private static final String TAG = "MSDiagnostic";
    private static final String TITLE = "MediaSession Diagnostic";
    private static final long DIAGNOSTIC_ACTIONS = PlaybackState.ACTION_PLAY | PlaybackState.ACTION_PAUSE
            | PlaybackState.ACTION_PLAY_PAUSE | PlaybackState.ACTION_SKIP_TO_NEXT
            | PlaybackState.ACTION_SKIP_TO_PREVIOUS | PlaybackState.ACTION_STOP;
    static final int ENABLED = 1;
    static final int RELAY = 2;

    // Service callbacks, settings and observers are serialized on the main thread.
    private static SessionAccessService connected;
    private static final Set<Runnable> observers = new LinkedHashSet<>();
    private static final ArrayDeque<String> entries = new ArrayDeque<>();
    private static int plays;
    private static int pauses;

    private MediaSession session;
    private SpotifyRelay relay;
    private boolean relayEnabled;
    private int publishedState;
    private String status = "service en attente de connexion";
    private AppOpsManager.OnOpChangedListener overlayWatcher;

    @Override public void onCreate() {
        super.onCreate();
        append("Service créé");
    }

    @Override public void onListenerConnected() {
        if (connected != null && connected != this) {
            connected.disconnect("service remplacé");
        }
        connected = this;
        if (overlayWatcher == null) {
            overlayWatcher = (op, pkg) -> getMainExecutor().execute(() -> {
                if (connected == this) {
                    reconcile("autorisation de superposition modifiée");
                }
            });
            getSystemService(AppOpsManager.class).startWatchingMode(
                    AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW, getPackageName(), overlayWatcher);
        }
        reconcile("service connecté, restauration");
    }

    @Override public void onListenerDisconnected() {
        disconnect("service déconnecté");
    }

    @Override public void onDestroy() {
        disconnect("service détruit");
        super.onDestroy();
    }

    private void disconnect(String reason) {
        if (connected == this) {
            connected = null;
        }
        if (overlayWatcher != null) {
            getSystemService(AppOpsManager.class).stopWatchingMode(overlayWatcher);
            overlayWatcher = null;
        }
        releaseSession(reason);
        append(reason);
    }

    private static SharedPreferences settings(Context context) {
        return context.getSharedPreferences("diagnostic", MODE_PRIVATE);
    }

    static int options(Context context) {
        return settings(context).getInt("options", 0);
    }

    static boolean changeOption(Context context, int flag, boolean value) {
        SharedPreferences preferences = settings(context);
        int previous = options(context);
        int next = value ? previous | flag : previous & ~flag;
        if (!preferences.edit().putInt("options", next).commit()) {
            // commit() can update the in-memory map before reporting a disk failure.
            boolean restored = preferences.edit().putInt("options", previous).commit();
            append("Erreur d’écriture du réglage ; retour à la valeur précédente, disque restauré=" + restored);
            return false;
        }
        if (connected != null) {
            connected.reconcile("réglage utilisateur enregistré");
        } else {
            append("Réglage enregistré : " + describeOptions(next) + ", service non connecté");
        }
        return true;
    }

    static boolean accessGranted(Context context) {
        ComponentName service = new ComponentName(context, SessionAccessService.class);
        return context.getSystemService(NotificationManager.class).isNotificationListenerAccessGranted(service);
    }

    static String accessState(Context context) {
        if (!accessGranted(context)) return "autorisation manquante";
        return connected == null ? "service en attente de connexion" : "connecté";
    }

    static String sessionStatus(Context context) {
        if ((options(context) & ENABLED) == 0) return "inactive (OFF)";
        return connected == null ? "indisponible : " + accessState(context) : connected.status;
    }

    private void reconcile(String reason) {
        int options = options(this);
        boolean enabled = (options & ENABLED) != 0;
        boolean nextRelay = (options & RELAY) != 0;
        boolean access = accessGranted(this);
        boolean overlay = Settings.canDrawOverlays(this);
        append(reason + " : " + describeOptions(options) + ", accès notifications=" + access
                + ", SYSTEM_ALERT_WINDOW=" + overlay);
        if (!enabled || !access || (nextRelay && !overlay)) {
            releaseSession(reason);
            status = !enabled ? "inactive (OFF)" : "indisponible : "
                    + (!access ? "accès aux notifications manquant" : "autorisation de superposition manquante");
        } else {
            try {
                boolean modeChanged = relayEnabled != nextRelay;
                relayEnabled = nextRelay;
                if (session == null) {
                    session = new MediaSession(this, TAG);
                    session.setCallback(new DiagnosticCallback(session));
                    session.setMetadata(new MediaMetadata.Builder()
                            .putString(MediaMetadata.METADATA_KEY_TITLE, TITLE).build());
                    publishState(null);
                    session.setActive(true);
                    append("Session créée et activée : " + reason);
                } else if (modeChanged) {
                    stopRelay("changement de mode");
                    publishState(null);
                }
                updateStatus();
            } catch (RuntimeException error) {
                releaseSession("échec de configuration");
                status = "erreur : activation impossible";
                append("Activation impossible : " + error);
            }
        }
        notifyObservers();
    }

    private static String describeOptions(int options) {
        return ((options & ENABLED) != 0 ? "ON" : "OFF")
                + ((options & RELAY) != 0 ? " relais" : " diagnostic");
    }

    private void relayCommand(SpotifyRelay.Command command) {
        if (!accessGranted(this) || !Settings.canDrawOverlays(this)) {
            append("SPOTIFY " + command + " refusé : prérequis manquant");
            reconcile("prérequis perdu");
            return;
        }
        if (relay == null) {
            relay = new SpotifyRelay(this, SessionAccessService::append, this::publishState);
        }
        relay.request(command);
    }

    private void stopRelay(String reason) {
        if (relay != null) {
            relay.stop(reason);
            relay = null;
        }
    }

    private void releaseSession(String reason) {
        MediaSession previous = session;
        session = null;
        try {
            stopRelay(reason);
        } finally {
            if (previous != null) {
                try {
                    previous.setCallback(null);
                    previous.setActive(false);
                } finally {
                    previous.release();
                }
                append("Session libérée : " + reason);
            }
        }
    }

    private void publishState(PlaybackState state) {
        if (session == null) return;
        if (state == null) {
            state = new PlaybackState.Builder()
                    .setActions(relayEnabled ? PlaybackState.ACTION_PLAY : DIAGNOSTIC_ACTIONS)
                    .setState(PlaybackState.STATE_PAUSED, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 0f)
                    .build();
            append("État de secours publié : PAUSED actions=0x" + Long.toHexString(state.getActions()));
        }
        session.setPlaybackState(state);
        publishedState = state.getState();
        updateStatus();
        notifyObservers();
    }

    private void updateStatus() {
        status = "active (état Android publié : " + publishedState + ")";
    }

    static void observe(Runnable observer) {
        observers.add(observer);
        observer.run();
    }

    static void unobserve(Runnable observer) {
        observers.remove(observer);
    }

    private static void notifyObservers() {
        for (Runnable observer : observers) observer.run();
    }

    static String counters() {
        return "Callbacks Play : " + plays + "   Pause : " + pauses;
    }

    static String journal() {
        return String.join("\n", entries);
    }

    static void clearJournal() {
        entries.clear();
        notifyObservers();
    }

    static void append(String message) {
        String entry = OffsetDateTime.now() + " pid=" + Process.myPid() + " " + message;
        Log.i(TAG, entry);
        if (entries.size() == 200) entries.removeFirst();
        entries.addLast(entry);
        notifyObservers();
    }

    private final class DiagnosticCallback extends MediaSession.Callback {
        private final MediaSession owner;

        DiagnosticCallback(MediaSession owner) {
            this.owner = owner;
        }

        private String controller() {
            try {
                RemoteUserInfo caller = owner.getCurrentControllerInfo();
                return "package=" + caller.getPackageName() + " uid=" + availableId(caller.getUid())
                        + " pid=" + availableId(caller.getPid());
            } catch (IllegalStateException error) {
                return "package=indisponible uid=indisponible pid=indisponible";
            }
        }

        private String availableId(int id) {
            return id < 0 ? "indisponible" : Integer.toString(id);
        }

        private void record(String callback) {
            if (session == owner) append("CALLBACK " + callback + " " + controller());
        }

        @Override public void onPlay() {
            if (session != owner) return;
            plays++;
            record("onPlay");
            if (session == owner && relayEnabled) {
                relayCommand(SpotifyRelay.Command.PLAY);
            }
        }

        @Override public void onPause() {
            if (session != owner) return;
            pauses++;
            record("onPause");
            if (session == owner && relayEnabled) {
                relayCommand(SpotifyRelay.Command.PAUSE);
            }
        }

        @Override public boolean onMediaButtonEvent(Intent intent) {
            if (session != owner) return false;
            KeyEvent key = intent == null ? null : intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent.class);
            if (key == null) {
                append("KEY_RAW onMediaButtonEvent " + controller() + " KeyEvent indisponible");
                return false;
            }
            append("KEY_RAW onMediaButtonEvent " + controller()
                    + " action=" + key.getAction()
                    + " key=" + KeyEvent.keyCodeToString(key.getKeyCode())
                    + " repeat=" + key.getRepeatCount() + " source=0x" + Integer.toHexString(key.getSource())
                    + " event=" + key);
            return !relayEnabled;
        }

        @Override public void onSkipToNext() { record("onSkipToNext"); }
        @Override public void onSkipToPrevious() { record("onSkipToPrevious"); }
        @Override public void onStop() { record("onStop"); }
        @Override public void onPrepare() { record("onPrepare"); }
        @Override public void onPrepareFromMediaId(String id, Bundle extras) { record("onPrepareFromMediaId"); }
        @Override public void onPrepareFromSearch(String query, Bundle extras) { record("onPrepareFromSearch"); }
        @Override public void onPrepareFromUri(Uri uri, Bundle extras) { record("onPrepareFromUri"); }
        @Override public void onPlayFromMediaId(String id, Bundle extras) { record("onPlayFromMediaId"); }
        @Override public void onPlayFromSearch(String query, Bundle extras) { record("onPlayFromSearch"); }
        @Override public void onPlayFromUri(Uri uri, Bundle extras) { record("onPlayFromUri"); }
        @Override public void onFastForward() { record("onFastForward"); }
        @Override public void onRewind() { record("onRewind"); }
        @Override public void onSeekTo(long position) { record("onSeekTo"); }
        @Override public void onSkipToQueueItem(long id) { record("onSkipToQueueItem"); }
        @Override public void onSetRating(Rating rating) { record("onSetRating"); }
        @Override public void onSetPlaybackSpeed(float speed) { record("onSetPlaybackSpeed"); }
        @Override public void onCommand(String command, Bundle args, ResultReceiver receiver) {
            record("onCommand");
        }
        @Override public void onCustomAction(String action, Bundle extras) { record("onCustomAction"); }
    }
}

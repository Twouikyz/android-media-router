package com.androidmediarouter.app.infra;

import android.app.AppOpsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Process;
import android.service.notification.NotificationListenerService;
import android.util.Log;
import com.androidmediarouter.app.RelayApplication;

public final class SessionAccessService extends NotificationListenerService {
    private boolean connected;
    private final AppOpsManager.OnOpChangedListener overlay = (op, pkg) ->
            getMainExecutor().execute(this::refresh);
    private final BroadcastReceiver packageChanges = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) { refresh(); }
    };

    @Override public void onListenerConnected() {
        if (connected) return;
        connected = true;
        getSystemService(AppOpsManager.class).startWatchingMode(
                AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW, getPackageName(), overlay);
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        filter.addDataSchemeSpecificPart(SpotifyAdapter.PACKAGE, android.os.PatternMatcher.PATTERN_LITERAL);
        registerReceiver(packageChanges, filter, Context.RECEIVER_NOT_EXPORTED);
        Log.i("MediaRouter", "Listener connecté pid=" + Process.myPid());
        application().connected(this);
    }

    @Override public void onListenerDisconnected() { disconnect(); }

    @Override public void onDestroy() {
        disconnect();
        super.onDestroy();
    }

    private void disconnect() {
        if (!connected) return;
        connected = false;
        application().disconnected(this);
        unregisterReceiver(packageChanges);
        getSystemService(AppOpsManager.class).stopWatchingMode(overlay);
        Log.i("MediaRouter", "Listener déconnecté pid=" + Process.myPid());
    }

    private void refresh() {
        if (connected) application().relay().refresh();
    }

    private RelayApplication application() { return (RelayApplication) getApplication(); }
}

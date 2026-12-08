package com.androidmediarouter.app.infra;

import android.app.NotificationManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.provider.Settings;
import com.androidmediarouter.app.application.Ports;

public final class AndroidEnvironment implements Ports.EnvironmentPort {
    private final Context context;

    public AndroidEnvironment(Context context) { this.context = context; }

    @Override public boolean spotifyInstalled() {
        try {
            context.getPackageManager().getPackageInfo(SpotifyAdapter.PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException error) {
            return false;
        }
    }

    @Override public boolean notificationsGranted() {
        return context.getSystemService(NotificationManager.class)
                .isNotificationListenerAccessGranted(new ComponentName(context, SessionAccessService.class));
    }

    @Override public boolean overlayGranted() { return Settings.canDrawOverlays(context); }

    public Intent notificationSettings() { return new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS); }

    public Intent overlaySettings() { return new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION); }
}

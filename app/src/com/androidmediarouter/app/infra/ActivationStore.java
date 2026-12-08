package com.androidmediarouter.app.infra;

import android.content.Context;
import android.content.SharedPreferences;
import com.androidmediarouter.app.application.Ports;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public final class ActivationStore implements Ports.ActivationStorePort {
    private static final String KEY = "enabled";
    private final Context context;
    private final ExecutorService disk = Executors.newSingleThreadExecutor();
    private Boolean persisted;
    private boolean loaded;

    public ActivationStore(Context context) { this.context = context; }

    private SharedPreferences preferences() { return context.getSharedPreferences("relay", Context.MODE_PRIVATE); }

    @Override public void load(Consumer<Boolean> loadedCallback) {
        disk.execute(() -> {
            SharedPreferences p = preferences();
            if (!loaded) {
                persisted = p.contains(KEY) ? p.getBoolean(KEY, false) : null;
                loaded = true;
            }
            Boolean value = persisted;
            context.getMainExecutor().execute(() -> loadedCallback.accept(value));
        });
    }

    @Override public void write(boolean value, Consumer<Boolean> saved) {
        disk.execute(() -> {
            SharedPreferences p = preferences();
            boolean success = p.edit().putBoolean(KEY, value).commit();
            if (success) {
                persisted = value;
            } else {
                SharedPreferences.Editor restore = p.edit();
                if (persisted == null) restore.remove(KEY);
                else restore.putBoolean(KEY, persisted);
                restore.commit();
            }
            context.getMainExecutor().execute(() -> saved.accept(success));
        });
    }
}

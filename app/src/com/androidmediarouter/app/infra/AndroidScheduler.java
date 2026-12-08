package com.androidmediarouter.app.infra;

import android.os.Handler;
import android.os.Looper;
import com.androidmediarouter.app.application.Ports;

public final class AndroidScheduler implements Ports.SchedulerPort {
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override public Runnable after(long milliseconds, Runnable task) {
        handler.postDelayed(task, milliseconds);
        return () -> handler.removeCallbacks(task);
    }
}

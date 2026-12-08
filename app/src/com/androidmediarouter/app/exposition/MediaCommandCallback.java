package com.androidmediarouter.app.exposition;

import android.content.Intent;
import android.media.session.MediaSession;
import android.util.Log;
import android.view.KeyEvent;
import com.androidmediarouter.app.application.RelayService;
import com.androidmediarouter.app.model.MediaCommand;
import java.util.function.BooleanSupplier;

public final class MediaCommandCallback extends MediaSession.Callback {
    private final MediaSession session;
    private final RelayService relay;
    private final BooleanSupplier current;

    public MediaCommandCallback(MediaSession session, RelayService relay, BooleanSupplier current) {
        this.session = session;
        this.relay = relay;
        this.current = current;
    }

    @Override public void onPlay() { forward(MediaCommand.PLAY); }

    @Override public void onPause() { forward(MediaCommand.PAUSE); }

    @Override public void onSkipToNext() { forward(MediaCommand.NEXT); }

    @Override public void onSkipToPrevious() { forward(MediaCommand.PREVIOUS); }

    private void forward(MediaCommand command) {
        if (!current.getAsBoolean()) return;
        String controller = "indisponible";
        try {
            controller = session.getCurrentControllerInfo().getPackageName();
        } catch (IllegalStateException unavailable) {
            // L’identité n’est pas une condition du relais.
        }
        Log.i("MediaRouter", "Callback " + command + " contrôleur=" + controller);
        relay.command(command);
    }

    @Override public boolean onMediaButtonEvent(Intent intent) {
        if (current.getAsBoolean() && intent != null) {
            KeyEvent key = intent.getParcelableExtra(Intent.EXTRA_KEY_EVENT, KeyEvent.class);
            if (key != null) Log.i("MediaRouter", "Touche brute " + key.getKeyCode() + " action=" + key.getAction());
        }
        return false;
    }
}

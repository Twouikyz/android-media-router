package com.androidmediarouter.app.exposition;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Bundle;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import com.androidmediarouter.app.RelayApplication;
import com.androidmediarouter.app.application.RelayService;
import com.androidmediarouter.app.model.RelayState;
import java.util.function.Consumer;

public final class MainActivity extends Activity {
    private final Consumer<RelayState> observer = this::render;
    private RelayService relay;
    private Switch enabled;
    private TextView status;
    private TextView spotify;
    private TextView notifications;
    private TextView overlay;
    private Button notificationSettings;
    private Button overlaySettings;
    private Button finishSetup;
    private boolean rendering;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        RelayApplication app = (RelayApplication) getApplication();
        relay = app.relay();
        ScrollView scroll = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(20 * getResources().getDisplayMetrics().density);
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(padding + safe.left, padding + safe.top, padding + safe.right, padding + safe.bottom);
            return insets;
        });
        text(content, getTitle().toString()).setTextSize(22);
        text(content, "Cible : Spotify");
        enabled = new Switch(this);
        enabled.setText("Relais multimédia");
        enabled.setSaveEnabled(false);
        enabled.setOnCheckedChangeListener((button, checked) -> {
            if (!rendering) relay.setEnabled(checked);
        });
        content.addView(enabled);
        status = text(content, "");
        spotify = text(content, "");
        notifications = text(content, "");
        notificationSettings = button(content, "Régler l’accès aux notifications",
                () -> openSettings(app.notificationSettings()));
        overlay = text(content, "");
        overlaySettings = button(content, "Régler l’affichage par-dessus les autres applications",
                () -> openSettings(app.overlaySettings()));
        text(content, "À vérifier manuellement : verrouillez l’application dans les récents "
                + "pour favoriser son maintien en arrière-plan.");
        finishSetup = button(content, "Terminer la configuration", relay::configure);
        scroll.addView(content);
        setContentView(scroll);
    }

    @Override protected void onStart() {
        super.onStart();
        relay.observe(observer);
    }

    @Override protected void onResume() {
        super.onResume();
        relay.refresh();
    }

    @Override protected void onStop() {
        relay.unobserve(observer);
        super.onStop();
    }

    private void render(RelayState state) {
        int color;
        String label;
        switch (state.status) {
            case NORMAL: color = Color.rgb(27, 105, 57); label = "Normal"; break;
            case ERROR: color = Color.rgb(168, 34, 34); label = "Erreur"; break;
            case UNAVAILABLE: color = Color.rgb(154, 77, 0); label = "Indisponible"; break;
            default: color = Color.DKGRAY; label = "Désactivé";
        }
        rendering = true;
        enabled.setChecked(Boolean.TRUE.equals(state.intention));
        rendering = false;
        enabled.setEnabled(state.intention != null && !state.saving);
        enabled.setThumbTintList(ColorStateList.valueOf(color));
        status.setTextColor(color);
        status.setText(label + " · " + state.reason);
        spotify.setText("Spotify : " + (state.spotify ? "✓ Installé" : "Absent"));
        notifications.setText("Accès aux notifications : "
                + (state.notifications ? "✓ Accordé" : "À configurer")
                + (state.connected ? " · service connecté" : " · service déconnecté"));
        overlay.setText("Affichage par-dessus les applications : "
                + (state.overlay ? "✓ Accordé" : "À configurer"));
        notificationSettings.setVisibility(state.notifications ? android.view.View.GONE : android.view.View.VISIBLE);
        overlaySettings.setVisibility(state.overlay ? android.view.View.GONE : android.view.View.VISIBLE);
        finishSetup.setVisibility(state.intention == null ? android.view.View.VISIBLE : android.view.View.GONE);
        finishSetup.setEnabled(state.ready() && !state.saving);
    }

    private void openSettings(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException | SecurityException error) {
            Toast.makeText(this, "Ouvrez les paramètres Android pour accorder cette autorisation.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private TextView text(LinearLayout parent, String value) {
        TextView view = new TextView(this);
        view.setText(value);
        parent.addView(view);
        return view;
    }

    private Button button(LinearLayout parent, String value, Runnable action) {
        Button view = new Button(this);
        view.setText(value);
        view.setOnClickListener(ignored -> action.run());
        parent.addView(view);
        return view;
    }
}

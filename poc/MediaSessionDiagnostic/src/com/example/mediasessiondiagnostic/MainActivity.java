package com.example.mediasessiondiagnostic;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Insets;
import android.content.ActivityNotFoundException;
import android.os.Bundle;
import android.provider.Settings;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;


public final class MainActivity extends Activity {
    private Switch enabled;
    private Switch relayMode;
    private TextView status;
    private TextView counters;
    private TextView journal;
    private TextView accessStatus;
    private TextView overlayStatus;
    private boolean rendering;
    private final Runnable observer = this::render;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int padding = Math.round(16 * getResources().getDisplayMetrics().density);
        content.setOnApplyWindowInsetsListener((view, insets) -> {
            Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(padding + safe.left, padding + safe.top,
                    padding + safe.right, padding + safe.bottom);
            return insets;
        });

        enabled = new Switch(this);
        enabled.setText("Session de diagnostic");
        enabled.setOnCheckedChangeListener((button, checked) -> changeOption(SessionAccessService.ENABLED, checked));
        content.addView(enabled);
        status = new TextView(this);
        content.addView(status);
        relayMode = new Switch(this);
        relayMode.setText("Relais Spotify Play/Pause");
        relayMode.setOnCheckedChangeListener((button, checked) -> changeOption(SessionAccessService.RELAY, checked));
        content.addView(relayMode);
        accessStatus = new TextView(this);
        content.addView(accessStatus);
        Button settings = new Button(this);
        settings.setText("Réglages de l’accès aux notifications");
        settings.setOnClickListener(view -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
        content.addView(settings);
        overlayStatus = new TextView(this);
        content.addView(overlayStatus);
        Button overlaySettings = new Button(this);
        overlaySettings.setText("Réglages de la superposition");
        overlaySettings.setOnClickListener(view -> openOverlaySettings());
        content.addView(overlaySettings);
        counters = new TextView(this);
        content.addView(counters);
        Button clear = new Button(this);
        clear.setText("Effacer le journal");
        clear.setOnClickListener(view -> SessionAccessService.clearJournal());
        content.addView(clear);
        journal = new TextView(this);
        journal.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(journal);
        content.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(content);
        SessionAccessService.append("Activity ouverte");
        render();
    }

    @Override protected void onStart() {
        super.onStart();
        SessionAccessService.observe(observer);
    }

    @Override protected void onResume() {
        super.onResume();
        render();
    }

    @Override protected void onStop() {
        SessionAccessService.unobserve(observer);
        super.onStop();
    }

    @Override protected void onDestroy() {
        SessionAccessService.append("Activity fermée");
        super.onDestroy();
    }

    private void changeOption(int flag, boolean value) {
        if (!rendering && !SessionAccessService.changeOption(this, flag, value)) {
            android.widget.Toast.makeText(this, "Échec de l’enregistrement du réglage",
                    android.widget.Toast.LENGTH_LONG).show();
        }
        if (!rendering) render();
    }

    private void render() {
        rendering = true;
        try {
            int options = SessionAccessService.options(this);
            enabled.setChecked((options & SessionAccessService.ENABLED) != 0);
            relayMode.setChecked((options & SessionAccessService.RELAY) != 0);
        } finally {
            rendering = false;
        }
        status.setText("Session : " + SessionAccessService.sessionStatus(this));
        accessStatus.setText("Accès aux sessions : " + SessionAccessService.accessState(this));
        overlayStatus.setText("Autorisation de superposition : "
                + (Settings.canDrawOverlays(this) ? "accordée" : "non accordée")
                + ". Elle peut permettre à Play d’ouvrir Spotify en arrière-plan.");
        counters.setText(SessionAccessService.counters());
        journal.setText(SessionAccessService.journal());
    }
    private void openOverlaySettings() {
        try {
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION));
        } catch (ActivityNotFoundException | SecurityException error) {
            SessionAccessService.append("Réglages de superposition indisponibles : " + error.getClass().getSimpleName());
            overlayStatus.append("\nOuvre les paramètres Android et cherche « Afficher par-dessus "
                    + "d’autres applications », puis sélectionne MediaSession Diagnostic.");
        }
    }

}

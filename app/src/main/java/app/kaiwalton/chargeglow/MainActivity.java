package app.kaiwalton.chargeglow;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private LinearLayout page;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        buildPage();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private TextView text(String value, int size, int color) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        return view;
    }

    private void buildPage() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(28), dp(22), dp(32));
        page.setBackgroundColor(Color.rgb(15, 18, 23));
        scroll.addView(page);
        setContentView(scroll);

        TextView title = text("ChargeGlow", 30, 0xFFF0F3F6);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        page.addView(title);

        TextView subtitle = text(
                "A minimal battery indicator for charging on OLED screens.",
                15, 0xFFADB8C3);
        LinearLayout.LayoutParams subtitleParams = params();
        subtitleParams.topMargin = dp(6);
        subtitleParams.bottomMargin = dp(22);
        page.addView(subtitle, subtitleParams);

        addSectionTitle("Charging display");
        TextView description = text(
                "Only a battery icon and percentage are shown. They stay near the lower centre of the screen and glide slowly around a small area, like a built-in charging display. The background is pure black and the indicator is deliberately dim.",
                14, 0xFFADB8C3);
        page.addView(description, params());

        TextView excluded = text(
                "No clock, date, charging label, or progress bar.",
                13, 0xFF8E9AA6);
        LinearLayout.LayoutParams excludedParams = params();
        excludedParams.topMargin = dp(12);
        page.addView(excluded, excludedParams);

        addSectionTitle("OLED protection");
        TextView protection = text(
                "The indicator moves continuously but slowly within a bounded lower-centre region. Its icon and percentage move as one unit so their layout stays consistent. The screen remains black everywhere else, and Android is asked to keep the DreamService dim. These measures reduce repeated pixel exposure, but cannot guarantee that burn-in will never happen.",
                14, 0xFFADB8C3);
        page.addView(protection, params());

        Button preview = button("Preview charging display");
        preview.setOnClickListener(v -> startActivity(new Intent(this, PreviewActivity.class)));
        page.addView(preview, buttonParams());

        Button systemSettings = button("Choose ChargeGlow as your screensaver");
        systemSettings.setOnClickListener(v -> openDreamSettings());
        page.addView(systemSettings, buttonParams());

        TextView instructions = text(
                "Setup: open Android's Screen saver settings, select ChargeGlow, then set When to start to While charging. Android controls when the real screensaver appears.",
                13, 0xFF8E9AA6);
        LinearLayout.LayoutParams instructionsParams = params();
        instructionsParams.topMargin = dp(10);
        page.addView(instructions, instructionsParams);
    }

    private LinearLayout.LayoutParams params() {
        return new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams p = params();
        p.topMargin = dp(12);
        return p;
    }

    private void addSectionTitle(String label) {
        TextView heading = text(label, 18, 0xFFE0E7ED);
        heading.setTypeface(null, android.graphics.Typeface.BOLD);
        LinearLayout.LayoutParams p = params();
        p.topMargin = dp(18);
        p.bottomMargin = dp(7);
        page.addView(heading, p);
    }

    private Button button(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        return button;
    }

    private void openDreamSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this,
                    "Open Settings > Display > Screen saver to select ChargeGlow.",
                    Toast.LENGTH_LONG).show();
        }
    }
}

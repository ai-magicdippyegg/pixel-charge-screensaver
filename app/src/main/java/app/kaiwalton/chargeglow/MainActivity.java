package app.kaiwalton.chargeglow;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Arrays;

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
        TextView subtitle = text("A quiet, OLED-conscious charging screensaver for your Pixel.", 15, 0xFFADB8C3);
        LinearLayout.LayoutParams subtitleParams = params();
        subtitleParams.topMargin = dp(6);
        subtitleParams.bottomMargin = dp(22);
        page.addView(subtitle, subtitleParams);

        addSectionTitle("Display");
        addCheck("Show clock", "show_clock", true);
        addCheck("Show date", "show_date", true);
        addCheck("Show battery percentage", "show_battery", true);
        addCheck("Show charging status", "show_status", true);
        addCheck("Show charging progress bar", "show_bar", false);
        addCheck("Use 24-hour time", "use_24_hour", android.text.format.DateFormat.is24HourFormat(this));

        addSectionTitle("Appearance");
        addSpinner("Colour", "theme", new String[]{"Soft white", "Amber", "Ice blue", "Mint"}, "Soft white");
        addSpinner("Text brightness", "brightness", new String[]{"Extra dim", "Low", "Medium", "Bright"}, "Extra dim");
        addSpinner("Layout size", "layout", new String[]{"Compact", "Balanced", "Large"}, "Balanced");

        addSectionTitle("OLED protection");
        TextView note = text("Extra dim text is the default, the progress bar starts hidden, and the full layout shifts periodically. Each display item also moves by a few pixels independently. These measures reduce repeated use of the same OLED pixels, but cannot guarantee that burn-in will never occur.", 14, 0xFFADB8C3);
        LinearLayout.LayoutParams noteParams = params();
        noteParams.bottomMargin = dp(12);
        page.addView(note, noteParams);
        addSpinner("Move the layout every", "drift_interval",
                new String[]{"20 seconds", "30 seconds", "45 seconds", "60 seconds", "90 seconds"}, "30 seconds");
        addSpinner("Movement range", "drift_distance",
                new String[]{"12 dp", "16 dp", "20 dp", "24 dp"}, "20 dp");

        Button preview = button("Preview screensaver");
        preview.setOnClickListener(v -> startActivity(new Intent(this, PreviewActivity.class)));
        page.addView(preview, buttonParams());

        Button systemSettings = button("Choose ChargeGlow as your screensaver");
        systemSettings.setOnClickListener(v -> openDreamSettings());
        page.addView(systemSettings, buttonParams());

        TextView instructions = text("Setup: open Android's Screen saver settings, select ChargeGlow, then set When to start to While charging (or your preferred option). Android controls when the real screensaver appears.", 13, 0xFF8E9AA6);
        LinearLayout.LayoutParams instructionsParams = params();
        instructionsParams.topMargin = dp(10);
        page.addView(instructions, instructionsParams);
    }

    private LinearLayout.LayoutParams params() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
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

    private void addCheck(String label, String key, boolean defaultValue) {
        CheckBox check = new CheckBox(this);
        check.setText(label);
        check.setTextSize(15);
        check.setTextColor(0xFFD5DDE5);
        check.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFF9FC7D6));
        check.setPadding(0, dp(3), 0, dp(3));
        check.setChecked(ChargePrefs.get(this).getBoolean(key, defaultValue));
        check.setOnCheckedChangeListener((button, checked) ->
                ChargePrefs.get(this).edit().putBoolean(key, checked).apply());
        page.addView(check, params());
    }

    private void addSpinner(String label, String key, String[] options, String fallback) {
        TextView heading = text(label, 14, 0xFFADB8C3);
        LinearLayout.LayoutParams labelParams = params();
        labelParams.topMargin = dp(10);
        page.addView(heading, labelParams);

        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, Arrays.asList(options));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        String selected;
        if ("drift_interval".equals(key)) {
            selected = ChargePrefs.get(this).getInt(key, 30) + " seconds";
        } else if ("drift_distance".equals(key)) {
            selected = ChargePrefs.get(this).getInt(key, 20) + " dp";
        } else {
            selected = ChargePrefs.get(this).getString(key, fallback);
        }
        int index = Arrays.asList(options).indexOf(selected);
        spinner.setSelection(Math.max(0, index));
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                String value = options[position];
                if ("drift_interval".equals(key) || "drift_distance".equals(key)) {
                    ChargePrefs.get(MainActivity.this).edit().putInt(key,
                            Integer.parseInt(value.substring(0, value.indexOf(' ')))).apply();
                } else {
                    ChargePrefs.get(MainActivity.this).edit().putString(key, value).apply();
                }
            }
            @Override public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        page.addView(spinner, params());
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        return b;
    }

    private void openDreamSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_DREAM_SETTINGS));
        } catch (Exception e) {
            Toast.makeText(this, "Open Settings > Display > Screen saver to select ChargeGlow.", Toast.LENGTH_LONG).show();
        }
    }
}

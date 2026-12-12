package app.kaiwalton.chargeglow;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

/**
 * Shared display used by the real Android DreamService and the in-app preview.
 * Its black background, subdued text, whole-layout drift and small independent
 * element offsets are intentional OLED-conscious design choices.
 */
final class ChargeDisplayView extends FrameLayout {
    private final Context appContext;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private final LinearLayout content;
    private final TextView clock;
    private final TextView date;
    private final TextView battery;
    private final TextView status;
    private final ProgressBar progress;
    private boolean running;
    private int batteryLevel = 0;
    private int batteryStatus = BatteryManager.BATTERY_STATUS_UNKNOWN;

    private final Runnable clockUpdater = new Runnable() {
        @Override public void run() {
            if (!running) return;
            refreshText();
            handler.postDelayed(this, 15000L);
        }
    };

    private final Runnable driftUpdater = new Runnable() {
        @Override public void run() {
            if (!running) return;
            shiftContent();
            scheduleDrift();
        }
    };

    ChargeDisplayView(Context context) {
        super(context);
        appContext = context.getApplicationContext();
        setBackgroundColor(Color.BLACK);
        setClickable(true);

        content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setGravity(Gravity.CENTER_HORIZONTAL);
        content.setMinimumWidth(dp(220));
        content.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);

        FrameLayout.LayoutParams contentParams = new FrameLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        addView(content, contentParams);

        clock = makeText(context, 64, Typeface.create("sans-serif-light", Typeface.NORMAL));
        date = makeText(context, 15, Typeface.create("sans-serif", Typeface.NORMAL));
        battery = makeText(context, 48, Typeface.create("sans-serif-light", Typeface.NORMAL));
        status = makeText(context, 13, Typeface.create("sans-serif-medium", Typeface.NORMAL));
        status.setLetterSpacing(0.12f);

        content.addView(clock, wrap());
        content.addView(date, withTopMargin(dp(4)));
        content.addView(battery, withTopMargin(dp(22)));
        content.addView(status, withTopMargin(dp(4)));

        progress = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(100);
        progress.setProgress(0);
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF101419));
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(dp(190), dp(3));
        progressParams.topMargin = dp(18);
        content.addView(progress, progressParams);

        refreshText();
    }

    private TextView makeText(Context context, int size, Typeface typeface) {
        TextView view = new TextView(context);
        view.setTextSize(size);
        view.setTypeface(typeface);
        view.setGravity(Gravity.CENTER);
        view.setIncludeFontPadding(false);
        view.setSingleLine(true);
        return view;
    }

    private LinearLayout.LayoutParams wrap() {
        return new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
    }

    private LinearLayout.LayoutParams withTopMargin(int margin) {
        LinearLayout.LayoutParams params = wrap();
        params.topMargin = margin;
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    void setBatteryIntent(Intent intent) {
        if (intent == null) return;
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        batteryStatus = intent.getIntExtra(BatteryManager.EXTRA_STATUS, BatteryManager.BATTERY_STATUS_UNKNOWN);
        if (level >= 0 && scale > 0) {
            batteryLevel = Math.max(0, Math.min(100, Math.round(level * 100f / scale)));
        }
        refreshText();
    }

    void start() {
        if (running) return;
        running = true;
        refreshText();
        shiftContent();
        handler.removeCallbacks(clockUpdater);
        handler.removeCallbacks(driftUpdater);
        handler.postDelayed(clockUpdater, 15000L);
        scheduleDrift();
    }

    void stop() {
        running = false;
        handler.removeCallbacks(clockUpdater);
        handler.removeCallbacks(driftUpdater);
        content.animate().cancel();
        clock.animate().cancel();
        date.animate().cancel();
        battery.animate().cancel();
        status.animate().cancel();
        progress.animate().cancel();
    }

    private void refreshText() {
        boolean is24 = ChargePrefs.use24Hour(appContext);
        String pattern = is24 ? "HH:mm" : "h:mm a";
        clock.setText(new SimpleDateFormat(pattern, Locale.getDefault()).format(new Date()));
        date.setText(DateFormat.getMediumDateFormat(appContext).format(new Date()));
        battery.setText(batteryLevel + "%");

        String state;
        if (batteryStatus == BatteryManager.BATTERY_STATUS_FULL || batteryLevel >= 100) {
            state = "FULLY CHARGED";
        } else if (batteryStatus == BatteryManager.BATTERY_STATUS_CHARGING) {
            state = "CHARGING";
        } else if (batteryStatus == BatteryManager.BATTERY_STATUS_DISCHARGING) {
            state = "NOT CHARGING";
        } else {
            state = "POWER CONNECTED";
        }
        status.setText(state);

        clock.setVisibility(ChargePrefs.showClock(appContext) ? VISIBLE : GONE);
        date.setVisibility(ChargePrefs.showDate(appContext) ? VISIBLE : GONE);
        battery.setVisibility(ChargePrefs.showBattery(appContext) ? VISIBLE : GONE);
        status.setVisibility(ChargePrefs.showStatus(appContext) ? VISIBLE : GONE);
        progress.setVisibility(ChargePrefs.showBar(appContext) ? VISIBLE : GONE);
        progress.setProgress(batteryLevel);

        int accent = ChargePrefs.accent(appContext);
        int alpha = ChargePrefs.textAlpha(appContext);
        int textColor = Color.argb(alpha, Color.red(accent), Color.green(accent), Color.blue(accent));
        clock.setTextColor(textColor);
        date.setTextColor(Color.argb(Math.max(34, alpha - 30), Color.red(accent), Color.green(accent), Color.blue(accent)));
        battery.setTextColor(textColor);
        status.setTextColor(Color.argb(Math.max(32, alpha - 24), Color.red(accent), Color.green(accent), Color.blue(accent)));
        progress.setProgressTintList(ColorStateList.valueOf(textColor));
        clock.setTextSize(ChargePrefs.titleSize(appContext));
        battery.setTextSize(ChargePrefs.batterySize(appContext));
        requestLayout();
    }

    private void scheduleDrift() {
        int seconds = Math.max(15, Math.min(120, ChargePrefs.driftInterval(appContext)));
        handler.postDelayed(driftUpdater, seconds * 1000L);
    }

    private void shiftContent() {
        if (content.getWidth() == 0 || content.getHeight() == 0) {
            content.post(this::shiftContent);
            return;
        }

        int range = Math.max(4, Math.min(32, ChargePrefs.driftDistance(appContext)));
        float density = getResources().getDisplayMetrics().density;
        float x = (random.nextInt(range * 2 + 1) - range) * density;
        float y = (random.nextInt(range * 2 + 1) - range) * density;

        content.animate().cancel();
        content.animate().translationX(x).translationY(y).setDuration(900L).start();

        // Each item also receives its own tiny offset so the same glyphs do not
        // always occupy identical pixels relative to the other display items.
        shiftElement(clock, density);
        shiftElement(date, density);
        shiftElement(battery, density);
        shiftElement(status, density);
        shiftElement(progress, density);
    }

    private void shiftElement(View view, float density) {
        float radius = 3f * density;
        float x = (random.nextFloat() * 2f - 1f) * radius;
        float y = (random.nextFloat() * 2f - 1f) * radius;
        view.animate().cancel();
        view.animate().translationX(x).translationY(y).setDuration(900L).start();
    }
}

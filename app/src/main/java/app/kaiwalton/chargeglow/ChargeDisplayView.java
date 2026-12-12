package app.kaiwalton.chargeglow;

import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.BatteryManager;
import android.view.Gravity;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Random;

/**
 * Minimal charging indicator shared by the real DreamService and its preview.
 * The battery icon and percentage move together through most of the screen,
 * with a safety margin around every edge.
 */
final class ChargeDisplayView extends FrameLayout {
    private static final int INDICATOR_COLOR = Color.argb(66, 220, 228, 236);

    private final LinearLayout indicator;
    private final BatteryIconView batteryIcon;
    private final TextView percentage;
    private final Random random = new Random();
    private boolean running;
    private boolean hasTarget;
    private float targetX;
    private float targetY;
    private int batteryLevel;

    ChargeDisplayView(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);
        setClickable(true);

        indicator = new LinearLayout(context);
        indicator.setOrientation(LinearLayout.HORIZONTAL);
        indicator.setGravity(Gravity.CENTER_VERTICAL);
        indicator.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);

        batteryIcon = new BatteryIconView(context);
        batteryIcon.setBatteryLevel(batteryLevel);
        batteryIcon.setTint(INDICATOR_COLOR);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(22), dp(34));
        indicator.addView(batteryIcon, iconParams);

        percentage = new TextView(context);
        percentage.setTextSize(30);
        percentage.setTypeface(android.graphics.Typeface.create(
                "sans-serif-light", android.graphics.Typeface.NORMAL));
        percentage.setTextColor(INDICATOR_COLOR);
        percentage.setGravity(Gravity.CENTER_VERTICAL);
        percentage.setIncludeFontPadding(false);
        percentage.setSingleLine(true);
        percentage.setText(batteryLevel + "%");

        LinearLayout.LayoutParams percentageParams = new LinearLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
        percentageParams.leftMargin = dp(9);
        indicator.addView(percentage, percentageParams);
        indicator.setContentDescription("Battery " + batteryLevel + " percent");

        // Centre is only the starting point. Animation destinations are
        // selected throughout a large safe rectangle inside the screen.
        FrameLayout.LayoutParams indicatorParams = new FrameLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        addView(indicator, indicatorParams);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    void setBatteryIntent(Intent intent) {
        if (intent == null) return;
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        if (level >= 0 && scale > 0) {
            batteryLevel = Math.max(0, Math.min(100, Math.round(level * 100f / scale)));
            percentage.setText(batteryLevel + "%");
            batteryIcon.setBatteryLevel(batteryLevel);
            indicator.setContentDescription("Battery " + batteryLevel + " percent");
        }
    }

    void start() {
        if (running) return;
        running = true;
        hasTarget = false;
        moveToNextPosition();
    }

    void stop() {
        running = false;
        indicator.animate().cancel();
    }

    private void moveToNextPosition() {
        if (!running) return;
        if (getWidth() == 0 || getHeight() == 0
                || indicator.getWidth() == 0 || indicator.getHeight() == 0) {
            indicator.post(this::moveToNextPosition);
            return;
        }

        float width = getWidth();
        float height = getHeight();
        float marginX = Math.max(dp(24), width * 0.08f);
        float marginY = Math.max(dp(30), height * 0.08f);

        // Bounds apply to the entire indicator, not just its centre, so no
        // part of the icon or percentage touches the screen edges.
        float minLeft = marginX;
        float maxLeft = width - marginX - indicator.getWidth();
        float minTop = marginY;
        float maxTop = height - marginY - indicator.getHeight();

        if (maxLeft < minLeft) {
            minLeft = maxLeft = (width - indicator.getWidth()) / 2f;
        }
        if (maxTop < minTop) {
            minTop = maxTop = (height - indicator.getHeight()) / 2f;
        }

        float baseLeft = (width - indicator.getWidth()) / 2f;
        float baseTop = (height - indicator.getHeight()) / 2f;

        float nextX = 0f;
        float nextY = 0f;
        float minTravel = Math.max(dp(90),
                Math.min(maxLeft - minLeft, maxTop - minTop) * 0.16f);

        // Avoid tiny back-and-forth movements. Each new destination should
        // be meaningfully separated from the previous one.
        for (int attempt = 0; attempt < 40; attempt++) {
            float left = minLeft + random.nextFloat() * (maxLeft - minLeft);
            float top = minTop + random.nextFloat() * (maxTop - minTop);
            nextX = left - baseLeft;
            nextY = top - baseTop;

            if (!hasTarget || Math.hypot(nextX - targetX, nextY - targetY) >= minTravel) {
                break;
            }
        }

        float currentX = indicator.getTranslationX();
        float currentY = indicator.getTranslationY();
        float density = getResources().getDisplayMetrics().density;
        float distanceDp = (float) (Math.hypot(nextX - currentX, nextY - currentY) / density);

        // A gentle, roughly constant drift speed. Full-screen moves take a
        // couple of minutes; short moves still get a slow transition.
        long duration = Math.max(45000L, Math.min(180000L,
                (long) (distanceDp / 4.5f * 1000f)));

        targetX = nextX;
        targetY = nextY;
        hasTarget = true;

        indicator.animate().cancel();
        indicator.animate()
                .translationX(nextX)
                .translationY(nextY)
                .setDuration(duration)
                .setInterpolator(new LinearInterpolator())
                .withEndAction(() -> {
                    if (running) moveToNextPosition();
                })
                .start();
    }

    /** A subdued outline battery whose interior fill follows the current level. */
    private static final class BatteryIconView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int level;
        private int tint = INDICATOR_COLOR;

        BatteryIconView(Context context) {
            super(context);
        }

        void setBatteryLevel(int value) {
            level = Math.max(0, Math.min(100, value));
            invalidate();
        }

        void setTint(int color) {
            tint = color;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float d = getResources().getDisplayMetrics().density;
            float width = getWidth();
            float height = getHeight();
            float stroke = 1.6f * d;

            RectF body = new RectF(
                    2.5f * d,
                    6.5f * d,
                    width - 2.5f * d,
                    height - 2.0f * d);

            paint.setColor(tint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            canvas.drawRoundRect(body, 3.0f * d, 3.0f * d, paint);

            paint.setStyle(Paint.Style.FILL);
            RectF cap = new RectF(
                    width * 0.36f,
                    2.0f * d,
                    width * 0.64f,
                    6.8f * d);
            canvas.drawRoundRect(cap, 1.2f * d, 1.2f * d, paint);

            float inset = 3.8f * d;
            float innerHeight = Math.max(0f, body.height() - inset * 2f);
            float fillHeight = innerHeight * level / 100f;
            if (fillHeight > 0f) {
                RectF fill = new RectF(
                        body.left + inset,
                        body.bottom - inset - fillHeight,
                        body.right - inset,
                        body.bottom - inset);
                canvas.drawRoundRect(fill, 1.2f * d, 1.2f * d, paint);
            }
        }
    }
}

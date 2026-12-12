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
 * The battery icon and percentage move together within a small lower-centre
 * area. The black background and low-opacity indicator are intentional.
 */
final class ChargeDisplayView extends FrameLayout {
    private static final int INDICATOR_COLOR = Color.argb(66, 220, 228, 236);

    private final LinearLayout indicator;
    private final BatteryIconView batteryIcon;
    private final TextView percentage;
    private final Random random = new Random();
    private boolean running;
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

        FrameLayout.LayoutParams indicatorParams = new FrameLayout.LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
                Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        indicatorParams.bottomMargin = dp(170);
        addView(indicator, indicatorParams);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        if (height <= 0 || indicator == null) return;

        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) indicator.getLayoutParams();
        // Keep the indicator centred horizontally, roughly three-quarters down
        // the display, with enough room below it to feel like a charging AOD.
        params.bottomMargin = Math.round(height * 0.25f);
        indicator.setLayoutParams(params);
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
        moveToNextPosition();
    }

    void stop() {
        running = false;
        indicator.animate().cancel();
    }

    private void moveToNextPosition() {
        if (!running) return;
        if (indicator.getWidth() == 0 || indicator.getHeight() == 0) {
            indicator.post(this::moveToNextPosition);
            return;
        }

        // Stay close to the lower-centre anchor rather than wandering across
        // the screen. The icon and percentage always travel as one unit.
        float x = (random.nextFloat() * 2f - 1f) * dp(30);
        float y = (random.nextFloat() * 2f - 1f) * dp(22);
        long duration = 65000L + random.nextInt(25001);

        indicator.animate().cancel();
        indicator.animate()
                .translationX(x)
                .translationY(y)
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

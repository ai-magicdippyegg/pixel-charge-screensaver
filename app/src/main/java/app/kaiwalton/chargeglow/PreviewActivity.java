package app.kaiwalton.chargeglow;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class PreviewActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        ChargeDisplayView display = new ChargeDisplayView(this);
        Intent battery = registerReceiver(null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        display.setBatteryIntent(battery);
        display.start();
        display.setOnClickListener(v -> finish());
        root.addView(display, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        TextView close = new TextView(this);
        close.setText("Tap anywhere to close preview");
        close.setTextSize(11);
        close.setTextColor(0x668F9AA5);
        close.setGravity(Gravity.CENTER);
        close.setPadding(18, 12, 18, 12);
        FrameLayout.LayoutParams closeParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        closeParams.topMargin = 18;
        root.addView(close, closeParams);
        close.setOnClickListener(v -> finish());
        setContentView(root);
    }
}

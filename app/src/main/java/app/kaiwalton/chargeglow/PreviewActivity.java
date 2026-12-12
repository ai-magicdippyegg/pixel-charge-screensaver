package app.kaiwalton.chargeglow;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.FrameLayout;

public final class PreviewActivity extends Activity {
    private ChargeDisplayView display;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN
                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        FrameLayout root = new FrameLayout(this);
        display = new ChargeDisplayView(this);

        Intent battery = registerReceiver(
                null, new android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        display.setBatteryIntent(battery);
        display.start();
        display.setOnClickListener(v -> finish());

        root.addView(display, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
    }

    @Override
    protected void onDestroy() {
        if (display != null) display.stop();
        super.onDestroy();
    }
}

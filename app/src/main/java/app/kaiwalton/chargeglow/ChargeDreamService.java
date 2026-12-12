package app.kaiwalton.chargeglow;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.service.dreams.DreamService;

/** Android-managed screensaver. Android decides when it starts and stops. */
public final class ChargeDreamService extends DreamService {
    private ChargeDisplayView display;
    private boolean receiverRegistered;

    private final BroadcastReceiver updates = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            if (display != null && Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) {
                display.setBatteryIntent(intent);
            }
        }
    };

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        // Do not request a bright display; Android can keep the dream dim.
        setScreenBright(false);

        display = new ChargeDisplayView(this);
        Intent battery = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        display.setBatteryIntent(battery);
        setContentView(display);
    }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        if (display != null) display.start();

        IntentFilter filter = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            registerReceiver(updates, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(updates, filter);
        }
        receiverRegistered = true;
    }

    @Override
    public void onDreamingStopped() {
        if (display != null) display.stop();
        if (receiverRegistered) {
            try {
                unregisterReceiver(updates);
            } catch (IllegalArgumentException ignored) {
                // The system may already have detached the service.
            }
            receiverRegistered = false;
        }
        super.onDreamingStopped();
    }

    @Override
    public void onDetachedFromWindow() {
        if (display != null) display.stop();
        super.onDetachedFromWindow();
    }
}

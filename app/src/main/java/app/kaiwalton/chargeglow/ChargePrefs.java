package app.kaiwalton.chargeglow;

import android.content.Context;
import android.content.SharedPreferences;

final class ChargePrefs {
    static final String FILE = "chargeglow_settings";

    private ChargePrefs() {}

    static SharedPreferences get(Context context) {
        return context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    static boolean showClock(Context c) { return get(c).getBoolean("show_clock", true); }
    static boolean showDate(Context c) { return get(c).getBoolean("show_date", true); }
    static boolean showBattery(Context c) { return get(c).getBoolean("show_battery", true); }
    static boolean showStatus(Context c) { return get(c).getBoolean("show_status", true); }
    static boolean showBar(Context c) { return get(c).getBoolean("show_bar", false); }
    static boolean use24Hour(Context c) { return get(c).getBoolean("use_24_hour", android.text.format.DateFormat.is24HourFormat(c)); }
    static String theme(Context c) { return get(c).getString("theme", "Soft white"); }
    static String brightness(Context c) { return get(c).getString("brightness", "Extra dim"); }
    static String layout(Context c) { return get(c).getString("layout", "Balanced"); }
    static int driftInterval(Context c) { return get(c).getInt("drift_interval", 30); }
    static int driftDistance(Context c) { return get(c).getInt("drift_distance", 20); }

    static int textAlpha(Context c) {
        switch (brightness(c)) {
            case "Extra dim": return 66;
            case "Medium": return 142;
            case "Bright": return 184;
            case "Low":
            default: return 104;
        }
    }

    static int accent(Context c) {
        switch (theme(c)) {
            case "Amber": return 0xFFE4BD7D;
            case "Ice blue": return 0xFFA9C9DE;
            case "Mint": return 0xFFA9D4BE;
            case "Soft white":
            default: return 0xFFD5DEE6;
        }
    }

    static int titleSize(Context c) {
        switch (layout(c)) {
            case "Compact": return 48;
            case "Large": return 76;
            case "Balanced":
            default: return 64;
        }
    }

    static int batterySize(Context c) {
        switch (layout(c)) {
            case "Compact": return 38;
            case "Large": return 58;
            case "Balanced":
            default: return 48;
        }
    }
}

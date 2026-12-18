package com.example.lockclock;

import android.content.Context;
import android.content.SharedPreferences;

final class Prefs {
    private final SharedPreferences sp;

    Prefs(Context c) {
        sp = c.getApplicationContext().getSharedPreferences("lockclock", Context.MODE_PRIVATE);
    }

    int size() { return sp.getInt("size", 60); }
    void setSize(int v) { sp.edit().putInt("size", v).apply(); }

    boolean brightnessOn() { return sp.getBoolean("bright_on", false); }
    void setBrightnessOn(boolean v) { sp.edit().putBoolean("bright_on", v).apply(); }

    int brightness() { return sp.getInt("bright", 20); }
    void setBrightness(int v) { sp.edit().putInt("bright", v).apply(); }

    boolean showDate() { return sp.getBoolean("date", true); }
    void setShowDate(boolean v) { sp.edit().putBoolean("date", v).apply(); }

    boolean keepOn() { return sp.getBoolean("keep_on", false); }
    void setKeepOn(boolean v) { sp.edit().putBoolean("keep_on", v).apply(); }

    boolean onlyCharging() { return sp.getBoolean("charging", false); }
    void setOnlyCharging(boolean v) { sp.edit().putBoolean("charging", v).apply(); }

    /** 0 = авто, 1 = вертикально, 2 = горизонтально */
    int orientation() { return sp.getInt("orient", 0); }
    void setOrientation(int v) { sp.edit().putInt("orient", v).apply(); }

    boolean running() { return sp.getBoolean("running", false); }
    void setRunning(boolean v) { sp.edit().putBoolean("running", v).apply(); }
}

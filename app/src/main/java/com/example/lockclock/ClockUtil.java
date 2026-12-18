package com.example.lockclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.Paint;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.widget.TextView;

final class ClockUtil {
    private ClockUtil() {}

    /** Подгоняет размер текста часов под ширину/высоту области и настройку размера. */
    static void apply(TextView clock, TextView date, Prefs p, int w, int h) {
        if (w <= 0 || h <= 0) return;
        float frac = 0.25f + 0.70f * p.size() / 100f;
        Paint paint = new Paint(clock.getPaint());
        paint.setTextSize(100f);
        float base = paint.measureText("00:00");
        if (base <= 0) return;
        float size = 100f * (w * frac) / base;
        size = Math.min(size, h * 0.45f);
        clock.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        date.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * 0.2f);
        date.setVisibility(p.showDate() ? View.VISIBLE : View.GONE);
    }

    static int orientationFlag(int v) {
        switch (v) {
            case 1: return ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
            case 2: return ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE;
            default: return ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
        }
    }

    static void register(Context c, BroadcastReceiver r, IntentFilter f) {
        if (Build.VERSION.SDK_INT >= 33) {
            c.registerReceiver(r, f, Context.RECEIVER_NOT_EXPORTED);
        } else {
            c.registerReceiver(r, f);
        }
    }
}

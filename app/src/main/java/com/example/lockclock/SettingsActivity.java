package com.example.lockclock;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.TextView;

public class SettingsActivity extends Activity {

    private Prefs p;
    private TextView clock, date;
    private View preview;
    private SeekBar brightBar;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_settings);
        p = new Prefs(this);

        clock = findViewById(R.id.clock);
        date = findViewById(R.id.date);
        preview = findViewById(R.id.preview);
        brightBar = findViewById(R.id.brightBar);

        preview.addOnLayoutChangeListener(
                (v, l, t, r, bt, ol, ot, orr, ob) -> updatePreview());

        SeekBar sizeBar = findViewById(R.id.sizeBar);
        sizeBar.setProgress(p.size());
        sizeBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                p.setSize(v);
                updatePreview();
            }
        });

        CheckBox cbBright = findViewById(R.id.cbBright);
        cbBright.setChecked(p.brightnessOn());
        brightBar.setProgress(p.brightness());
        brightBar.setEnabled(p.brightnessOn());
        cbBright.setOnCheckedChangeListener((v, on) -> {
            p.setBrightnessOn(on);
            brightBar.setEnabled(on);
            applyWindowBrightness();
        });
        brightBar.setOnSeekBarChangeListener(new SimpleSeek() {
            @Override
            public void onProgressChanged(SeekBar s, int v, boolean user) {
                p.setBrightness(v);
                applyWindowBrightness();
            }
        });

        CheckBox cbDate = findViewById(R.id.cbDate);
        cbDate.setChecked(p.showDate());
        cbDate.setOnCheckedChangeListener((v, on) -> {
            p.setShowDate(on);
            updatePreview();
        });

        CheckBox cbKeep = findViewById(R.id.cbKeepOn);
        cbKeep.setChecked(p.keepOn());
        cbKeep.setOnCheckedChangeListener((v, on) -> p.setKeepOn(on));

        CheckBox cbCharging = findViewById(R.id.cbCharging);
        cbCharging.setChecked(p.onlyCharging());
        cbCharging.setOnCheckedChangeListener((v, on) -> p.setOnlyCharging(on));

        RadioGroup og = findViewById(R.id.orientGroup);
        int o = p.orientation();
        og.check(o == 1 ? R.id.rbPortrait : o == 2 ? R.id.rbLandscape : R.id.rbAuto);
        og.setOnCheckedChangeListener((g, id) -> {
            if (id == R.id.rbPortrait) p.setOrientation(1);
            else if (id == R.id.rbLandscape) p.setOrientation(2);
            else p.setOrientation(0);
        });

        findViewById(R.id.btnDone).setOnClickListener(v -> finish());

        applyWindowBrightness();
    }

    private void updatePreview() {
        ClockUtil.apply(clock, date, p, preview.getWidth(), preview.getHeight());
    }

    private void applyWindowBrightness() {
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.screenBrightness = p.brightnessOn()
                ? Math.max(0.01f, p.brightness() / 100f)
                : WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
        getWindow().setAttributes(lp);
    }

    private abstract static class SimpleSeek implements SeekBar.OnSeekBarChangeListener {
        @Override public void onStartTrackingTouch(SeekBar s) {}
        @Override public void onStopTrackingTouch(SeekBar s) {}
    }
}

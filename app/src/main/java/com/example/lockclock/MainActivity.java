package com.example.lockclock;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private boolean pendingStart = false;
    private boolean askedNotif = false;
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        status = findViewById(R.id.status);

        findViewById(R.id.btnStart).setOnClickListener(v -> startFlow());
        findViewById(R.id.btnSettings).setOnClickListener(
                v -> startActivity(new Intent(this, SettingsActivity.class)));
        findViewById(R.id.btnStop).setOnClickListener(v -> {
            new Prefs(this).setRunning(false);
            ClockService.stop(this);
            Toast.makeText(this, R.string.stopped, Toast.LENGTH_SHORT).show();
            updateStatus();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (pendingStart && canOverlay()) {
            pendingStart = false;
            doStart();
        }
        updateStatus();
    }

    private void updateStatus() {
        status.setText(new Prefs(this).running() ? R.string.status_on : R.string.status_off);
    }

    private boolean canOverlay() {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this);
    }

    private void startFlow() {
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
                && !askedNotif) {
            askedNotif = true;
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            return;
        }
        if (!canOverlay()) {
            pendingStart = true;
            Toast.makeText(this, R.string.need_overlay, Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        doStart();
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] perms, int[] results) {
        super.onRequestPermissionsResult(code, perms, results);
        startFlow();
    }

    private void doStart() {
        new Prefs(this).setRunning(true);
        ClockService.start(this);
        Toast.makeText(this, R.string.started, Toast.LENGTH_LONG).show();
        finish();
    }
}

package com.ucstatusbar;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;

public class MainActivity extends Activity {
    private int dp(float value) { return (int)(value * getResources().getDisplayMetrics().density + 0.5f); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), dp(36), dp(24), dp(24));
        root.setBackgroundColor(Color.rgb(15, 20, 30));

        TextView title = new TextView(this);
        title.setText("UC Status Bar");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title, new LinearLayout.LayoutParams(-1, dp(64)));

        TextView info = new TextView(this);
        info.setText("A visual-only status overlay\nShows signal bars, 5G UC and a charging battery icon.\nIt does not enable or change your mobile network.");
        info.setTextColor(Color.LTGRAY);
        info.setTextSize(15);
        info.setGravity(Gravity.CENTER);
        root.addView(info, new LinearLayout.LayoutParams(-1, dp(120)));

        Button permission = new Button(this);
        permission.setText("Allow display over other apps");
        root.addView(permission, new LinearLayout.LayoutParams(-1, dp(54)));
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(i);
            }
        });

        Button start = new Button(this);
        start.setText("Show UC status overlay");
        root.addView(start, new LinearLayout.LayoutParams(-1, dp(54)));
        start.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startService(new Intent(this, OverlayService.class));
            } else {
                permission.performClick();
            }
        });

        Button stop = new Button(this);
        stop.setText("Hide overlay");
        root.addView(stop, new LinearLayout.LayoutParams(-1, dp(54)));
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));

        TextView note = new TextView(this);
        note.setText("Tip: If the overlay does not appear, allow this app in Android Settings → Special app access → Display over other apps.");
        note.setTextColor(Color.GRAY);
        note.setTextSize(13);
        note.setGravity(Gravity.CENTER);
        root.addView(note, new LinearLayout.LayoutParams(-1, dp(90)));
        setContentView(root);
    }
}

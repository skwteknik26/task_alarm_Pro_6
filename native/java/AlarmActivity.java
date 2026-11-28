package com.taskalarm.pro;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/** Layar alarm penuh di atas kunci layar: Matikan / Tunda 10 menit. */
public class AlarmActivity extends Activity {
    private TextView tvTitle;
    private TextView tvBody;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                | WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD);

        int pad = (int) (24 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.parseColor("#1e1b4b"));
        root.setPadding(pad, pad, pad, pad);

        TextView icon = new TextView(this);
        icon.setText("⏰");
        icon.setTextSize(72);
        icon.setGravity(Gravity.CENTER);

        tvTitle = new TextView(this);
        tvTitle.setTextColor(Color.WHITE);
        tvTitle.setTextSize(28);
        tvTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvTitle.setGravity(Gravity.CENTER);

        tvBody = new TextView(this);
        tvBody.setTextColor(Color.parseColor("#c7d2fe"));
        tvBody.setTextSize(18);
        tvBody.setGravity(Gravity.CENTER);
        tvBody.setPadding(0, pad / 2, 0, pad * 2);

        Button off = new Button(this);
        off.setText("Matikan");
        off.setTextSize(20);
        off.setOnClickListener(v -> stopAlarm());

        Button snooze = new Button(this);
        snooze.setText("Tunda 10 menit");
        snooze.setTextSize(18);
        snooze.setOnClickListener(v -> snooze());

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, pad / 2, 0, 0);

        root.addView(icon);
        root.addView(tvTitle);
        root.addView(tvBody);
        root.addView(off, lp);
        root.addView(snooze, lp);
        setContentView(root);
        fill(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        fill(intent);
    }

    private void fill(Intent i) {
        String t = i.getStringExtra("title");
        String bd = i.getStringExtra("body");
        tvTitle.setText(t == null ? "Alarm" : t);
        tvBody.setText(bd == null ? "" : bd);
    }

    private void stopAlarm() {
        stopService(new Intent(this, AlarmService.class));
        finish();
    }

    private void snooze() {
        try {
            Intent i = getIntent();
            int id = i.getIntExtra("id", 0);
            JSONObject a = new JSONObject();
            a.put("id", (id % 1000000000) + 1000000000); // id terpisah agar tak menimpa alarm berulang
            String t = i.getStringExtra("title");
            a.put("title", t == null ? "Alarm" : t);
            a.put("body", "Ditunda 10 menit");
            a.put("at", System.currentTimeMillis() + 10 * 60 * 1000L);
            a.put("sound", i.getStringExtra("sound") == null ? "" : i.getStringExtra("sound"));
            a.put("vib", i.getBooleanExtra("vib", true));
            a.put("repeat", "");
            a.put("dur", i.getIntExtra("dur", 60));
            AlarmStore.schedule(this, a);
        } catch (Exception ignored) { }
        stopAlarm();
    }
}

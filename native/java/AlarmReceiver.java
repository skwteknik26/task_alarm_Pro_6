package com.taskalarm.pro;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import androidx.core.content.ContextCompat;

import org.json.JSONObject;

/** Dipanggil AlarmManager saat waktu alarm tiba. */
public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        int id = intent.getIntExtra("id", 0);
        JSONObject a = AlarmStore.get(c, id);
        if (a == null) return;

        try {
            // Mulai layanan bunyi alarm
            Intent s = new Intent(c, AlarmService.class);
            s.putExtra("id", id);
            s.putExtra("title", a.optString("title", "Alarm"));
            s.putExtra("body", a.optString("body", ""));
            s.putExtra("sound", a.optString("sound", ""));
            s.putExtra("vib", a.optBoolean("vib", true));
            s.putExtra("dur", a.optInt("dur", 60));
            ContextCompat.startForegroundService(c, s);

            // Jadwalkan kejadian berikutnya bila berulang, kalau tidak hapus
            if (AlarmStore.isRepeat(a)) {
                a.put("at", AlarmStore.next(a.optLong("at"), a.optString("repeat")));
                AlarmStore.schedule(c, a);
            } else {
                AlarmStore.remove(c, id);
            }
        } catch (Exception ignored) { }
    }
}

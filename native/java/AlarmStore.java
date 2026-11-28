package com.taskalarm.pro;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Menyimpan alarm (agar bisa dipulihkan setelah reboot) dan menjadwalkannya via AlarmManager. */
final class AlarmStore {
    private AlarmStore() {}

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("taskalarm_alarms", Context.MODE_PRIVATE);
    }

    static void put(Context c, JSONObject a) {
        sp(c).edit().putString(String.valueOf(a.optInt("id")), a.toString()).apply();
    }

    static void remove(Context c, int id) {
        sp(c).edit().remove(String.valueOf(id)).apply();
    }

    static JSONObject get(Context c, int id) {
        try {
            String s = sp(c).getString(String.valueOf(id), null);
            return s == null ? null : new JSONObject(s);
        } catch (Exception e) {
            return null;
        }
    }

    static List<JSONObject> all(Context c) {
        List<JSONObject> out = new ArrayList<>();
        for (Map.Entry<String, ?> e : sp(c).getAll().entrySet()) {
            try {
                out.add(new JSONObject((String) e.getValue()));
            } catch (Exception ignored) { }
        }
        return out;
    }

    private static PendingIntent pending(Context c, int id) {
        Intent i = new Intent(c, AlarmReceiver.class);
        i.setAction("com.taskalarm.pro.ALARM");
        i.setData(Uri.parse("alarm://" + id));
        i.putExtra("id", id);
        return PendingIntent.getBroadcast(c, id, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Simpan lalu pasang alarm. */
    static void schedule(Context c, JSONObject a) {
        put(c, a);
        set(c, a);
    }

    static void set(Context c, JSONObject a) {
        int id = a.optInt("id");
        long at = a.optLong("at");
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = pending(c, id);
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent openPi = PendingIntent.getActivity(c, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, openPi), pi);
        } catch (Exception e) {
            am.set(AlarmManager.RTC_WAKEUP, at, pi);
        }
    }

    static void cancel(Context c, int id) {
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(pending(c, id));
        remove(c, id);
    }

    /** Waktu berikutnya untuk alarm berulang ("day" / "week"), selalu di masa depan. */
    static long next(long at, String repeat) {
        long step = "week".equals(repeat) ? 7L * 86400000L : 86400000L;
        long now = System.currentTimeMillis();
        while (at <= now) at += step;
        return at;
    }

    static boolean isRepeat(JSONObject a) {
        String r = a.optString("repeat", "");
        return "day".equals(r) || "week".equals(r);
    }
}

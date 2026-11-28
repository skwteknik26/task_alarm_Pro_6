package com.taskalarm.pro;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import org.json.JSONObject;

/** Memasang ulang semua alarm setelah HP restart / aplikasi diperbarui. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent intent) {
        long now = System.currentTimeMillis();
        for (JSONObject a : AlarmStore.all(c)) {
            try {
                if (a.optLong("at") <= now) {
                    if (AlarmStore.isRepeat(a)) {
                        a.put("at", AlarmStore.next(a.optLong("at"), a.optString("repeat")));
                        AlarmStore.put(c, a);
                    } else {
                        AlarmStore.remove(c, a.optInt("id"));
                        continue;
                    }
                }
                AlarmStore.set(c, a);
            } catch (Exception ignored) { }
        }
    }
}

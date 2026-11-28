package com.taskalarm.pro;

import android.app.AlarmManager;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

import org.json.JSONObject;

/** Jembatan JS: NativeAlarm.schedule / cancel / ensureAccess */
@CapacitorPlugin(name = "NativeAlarm")
public class AlarmPlugin extends Plugin {

    @PluginMethod
    public void schedule(PluginCall call) {
        try {
            Integer id = call.getInt("id");
            Double at = call.getDouble("at");
            if (id == null || at == null) {
                call.reject("id dan at wajib");
                return;
            }
            JSONObject a = new JSONObject();
            a.put("id", id.intValue());
            a.put("title", call.getString("title", "Alarm"));
            a.put("body", call.getString("body", ""));
            a.put("at", at.longValue());
            a.put("sound", call.getString("sound", ""));
            a.put("vib", call.getBoolean("vib", true));
            a.put("repeat", call.getString("repeat", ""));
            a.put("dur", call.getInt("dur", 60));
            AlarmStore.schedule(getContext(), a);
            call.resolve();
        } catch (Exception e) {
            call.reject(String.valueOf(e.getMessage()));
        }
    }

    @PluginMethod
    public void cancel(PluginCall call) {
        Integer id = call.getInt("id");
        if (id != null) AlarmStore.cancel(getContext(), id);
        call.resolve();
    }

    /** Membuka pengaturan izin alarm tepat waktu / layar penuh / tampil di atas aplikasi lain. */
    @PluginMethod
    public void ensureAccess(PluginCall call) {
        Context c = getContext();
        boolean force = call.getBoolean("force", false);
        Uri pkg = Uri.parse("package:" + c.getPackageName());
        Intent i = null;
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
            if (Build.VERSION.SDK_INT >= 31 && am != null && !am.canScheduleExactAlarms()) {
                i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, pkg);
            } else if (Build.VERSION.SDK_INT >= 34 && nm != null && !nm.canUseFullScreenIntent()) {
                i = new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, pkg);
            } else if (force && Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(c)) {
                i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg);
            }
            if (i != null) {
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                c.startActivity(i);
            }
        } catch (Exception ignored) { }
        call.resolve();
    }
}

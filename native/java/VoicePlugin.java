package com.taskalarm.pro;

import android.app.Activity;
import android.content.Intent;
import android.speech.RecognizerIntent;

import androidx.activity.result.ActivityResult;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.ActivityCallback;
import com.getcapacitor.annotation.CapacitorPlugin;

import java.util.ArrayList;

/** Input suara: membuka dialog pengenal suara Google, hasilnya {text}. */
@CapacitorPlugin(name = "VoiceInput")
public class VoicePlugin extends Plugin {

    @PluginMethod
    public void listen(PluginCall call) {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, call.getString("lang", "id-ID"));
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, call.getString("prompt", "Silakan bicara..."));
        try {
            startActivityForResult(call, i, "onVoiceResult");
        } catch (Exception e) {
            call.reject("Input suara tidak tersedia");
        }
    }

    @ActivityCallback
    private void onVoiceResult(PluginCall call, ActivityResult result) {
        if (call == null) return;
        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
            ArrayList<String> list = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (list != null && !list.isEmpty()) {
                JSObject o = new JSObject();
                o.put("text", list.get(0));
                call.resolve(o);
                return;
            }
        }
        call.reject("dibatalkan");
    }
}

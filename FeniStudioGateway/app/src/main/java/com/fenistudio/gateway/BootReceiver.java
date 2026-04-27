package com.fenistudio.gateway;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.core.content.ContextCompat;

/**
 * BootReceiver - ফোন রিস্টার্ট হলে Gateway অটো চালু হয়
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        SharedPreferences prefs = context.getSharedPreferences("FeniGateway", Context.MODE_PRIVATE);

        // আগে Active ছিল কিনা চেক করো
        if (prefs.getBoolean("is_active", false)) {
            Log.d("FeniGateway", "ফোন রিস্টার্ট হয়েছে - Gateway আবার চালু করা হচ্ছে");
            Intent serviceIntent = new Intent(context, GatewayService.class);
            ContextCompat.startForegroundService(context, serviceIntent);
        }
    }
}

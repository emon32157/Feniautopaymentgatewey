package com.fenistudio.gateway;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import androidx.core.app.NotificationCompat;

/**
 * GatewayService - Background-এ চালু থাকে
 * Android এই Service বন্ধ করতে পারবে না (Foreground Service)
 */
public class GatewayService extends Service {

    private static final String CHANNEL_ID   = "FeniGatewayChannel";
    private static final String CHANNEL_NAME = "Feni Studio Gateway";
    private static final int    NOTIF_ID     = 1001;

    @Override
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        startForeground(NOTIF_ID, buildNotification());
        // START_STICKY মানে হলো Android kill করলেও নিজেই আবার শুরু হবে
        return START_STICKY;
    }

    /**
     * Status Bar Notification তৈরি করে
     */
    private Notification buildNotification() {
        // Notification-এ ক্লিক করলে MainActivity খুলবে
        Intent openApp = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            this, 0, openApp,
            PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Feni Studio Gateway")
            .setContentText("● SMS Gateway চালু আছে")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)      // সরানো যাবে না
            .setSilent(true)       // শব্দ হবে না
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build();
    }

    /**
     * Android 8+ এর জন্য Notification Channel তৈরি
     */
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW  // শব্দ ছাড়া
            );
            channel.setDescription("bKash SMS Gateway চালু রাখে");
            channel.setShowBadge(false);

            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null; // Bound Service না
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        // Service বন্ধ হলে আবার শুরু করার চেষ্টা করো
        Intent broadcastIntent = new Intent(this, BootReceiver.class);
        sendBroadcast(broadcastIntent);
    }
}

package com.tj.testnotifier;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.os.IBinder;

/**
 * CI-only (DB1, section td): what Kestrel's "keep your page ready" service looks like to the system: a foreground service whose notification is ongoing and silent (IMPORTANCE_MIN: no status-bar icon, only in the shade),
 * started a moment AFTER the app was left. Not sticky, stopWithTask at its default (FALSE: a swipe or a Recents "Clear all" does NOT stop it; {@link HoldTaskService} declares true).
 */
public class HoldService extends Service {
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel("hold", "Hold", NotificationManager.IMPORTANCE_MIN));
        startForeground(2, new Notification.Builder(this, "hold")
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("HOLD " + getPackageName())
                .setContentText("keeping the page ready (CI test)")
                .setOngoing(true)
                .build());
        return START_NOT_STICKY;
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}

package com.tj.testnotifier;

import android.app.Activity;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;
import android.util.Log;

/**
 * CI-only (SO2, emulator section so): how the REAL Kestrel behaves when it is left (tjshea90/Browser, KeepReadyService + BrowserActivity, read 2026-12-26), which {@link HoldService} does not: the "keep the page ready"
 * service is asked for 2.5 s AFTER the app was left and the wish is dropped when the app comes back or its screen is destroyed first; the service ends itself when the card is removed (onTaskRemoved) and when the screen is
 * destroyed for good; the process ends itself 2 s after that. Nothing of Kestrel is in it.
 */
public class KestrelLike extends Service {
    static final long START_DELAY_MS = 2500, EXIT_DELAY_MS = 2000;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Runnable pending;
    private static boolean running, uiAlive;
    private static void say(String s) { Log.i("KLIKE", s); }
    private static final Runnable EXIT = new Runnable() { @Override public void run() { if (!uiAlive && !running) { say("process ends itself"); Process.killProcess(Process.myPid()); } } };

    static void shown(Context c) {
        uiAlive = true; MAIN.removeCallbacks(EXIT);
        if (pending != null) { MAIN.removeCallbacks(pending); pending = null; } else if (running) c.stopService(new Intent(c, KestrelLike.class));
    }
    static void left(final Context app) {
        if (pending != null) MAIN.removeCallbacks(pending);
        pending = new Runnable() { @Override public void run() { pending = null; if (uiAlive) app.startForegroundService(new Intent(app, KestrelLike.class)); } };
        MAIN.postDelayed(pending, START_DELAY_MS);
        say("left: the hold is asked for in " + START_DELAY_MS + " ms");
    }
    static void destroyed(Activity a) {
        if (a.isChangingConfigurations()) return;
        SystemClock.sleep(120);   // the real one closes its tabs here
        say("screen destroyed, finishing=" + a.isFinishing() + (pending != null ? ": the hold is dropped" : ""));
        if (pending != null) { MAIN.removeCallbacks(pending); pending = null; } else if (running && a.isFinishing()) a.stopService(new Intent(a, KestrelLike.class));
        uiAlive = false; MAIN.postDelayed(EXIT, EXIT_DELAY_MS);
    }

    @Override public void onCreate() { super.onCreate(); running = true; say("hold started"); }
    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel("keep_ready", "Keeping the page ready", NotificationManager.IMPORTANCE_MIN));
        startForeground(4713, new Notification.Builder(this, "keep_ready").setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).setShowWhen(false).setCategory(Notification.CATEGORY_SERVICE)
                .setContentTitle(getPackageName() + " is keeping your page ready").setContentText("For up to 1 hour. Tap to open.").build());
        return START_NOT_STICKY;
    }
    @Override public void onTaskRemoved(Intent root) { say("card removed: the hold ends itself"); stopForeground(true); stopSelf(); }
    @Override public void onDestroy() { super.onDestroy(); running = false; say("hold ended"); if (!uiAlive) MAIN.postDelayed(EXIT, EXIT_DELAY_MS); }
    @Override public IBinder onBind(Intent intent) { return null; }
}

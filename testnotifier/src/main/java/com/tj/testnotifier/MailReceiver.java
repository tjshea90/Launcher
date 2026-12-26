package com.tj.testnotifier;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * CI-only (SO2, emulator section so): notifications that arrive while the app is in the background, as a mail app shows new mail: {@code --ei n 3} messages in one group with its summary, on a channel that makes a sound;
 * {@code --ez silent true} on a silent channel instead (it then stands under Android 10's "Silent notifications" header); {@code --ez rows true}: every message is a row of its own (a panel longer than the screen). All of them can be cleared.
 * {@code --ez outlook true}: the mail stays unread and the app asks to be told when a notification is swept away (so Android starts a closed app for it): {@link MailApp}. {@code --ez read true}: all read, nothing is shown.
 */
public class MailReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if ("SWEPT".equals(i.getAction())) { Log.i("KLIKE", "mail: told that a notification was swept away"); return; }
        if (i.getBooleanExtra("read", false)) { MailApp.shown = 0; c.getSharedPreferences("mail", Context.MODE_PRIVATE).edit().clear().commit(); c.getSystemService(NotificationManager.class).cancelAll(); return; }
        if (i.getBooleanExtra("outlook", false)) { int k = Math.max(1, i.getIntExtra("n", 1)); c.getSharedPreferences("mail", Context.MODE_PRIVATE).edit().putInt("unread", k).commit(); show(c, k); return; }
        boolean silent = i.getBooleanExtra("silent", false), rows = i.getBooleanExtra("rows", false);
        int n = Math.max(1, i.getIntExtra("n", 1)), first = i.getIntExtra("first", 100);
        String ch = silent ? "mail_silent" : "mail";
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel(ch, silent ? "Silent" : "Mail", silent ? NotificationManager.IMPORTANCE_LOW : NotificationManager.IMPORTANCE_DEFAULT));
        for (int k = 0; k < n; k++) nm.notify(first + k, new Notification.Builder(c, ch).setSmallIcon(android.R.drawable.ic_dialog_email).setGroup(rows ? "row" + k : "box").setAutoCancel(true)
                .setContentTitle("Sender " + (k + 1)).setContentText("Test message " + (k + 1)).build());
        if (n > 1 && !rows) nm.notify(first - 1, new Notification.Builder(c, ch).setSmallIcon(android.R.drawable.ic_dialog_email).setGroup("box").setGroupSummary(true).setAutoCancel(true)
                .setContentTitle(n + " new messages").setStyle(new Notification.InboxStyle().addLine("Test message 1").addLine("Test message 2")).build());
        Log.i("KLIKE", "mail: " + n + (silent ? " silent" : "") + " posted by " + c.getPackageName());
    }

    /** {@code outlook}: every message and their heading, each with a word back to the app when it is swept away. */
    static void show(Context c, int n) {
        MailApp.shown = n;
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        nm.createNotificationChannel(new NotificationChannel("mail", "Mail", NotificationManager.IMPORTANCE_DEFAULT));
        for (int k = 0; k <= n; k++) {
            PendingIntent swept = PendingIntent.getBroadcast(c, k, new Intent(c, MailReceiver.class).setAction("SWEPT"), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            nm.notify(500 + k, new Notification.Builder(c, "mail").setSmallIcon(android.R.drawable.ic_dialog_email).setGroup("inbox").setGroupSummary(k == 0).setAutoCancel(true).setDeleteIntent(swept)
                    .setContentTitle(k == 0 ? n + " new messages" : "Sender " + k).setContentText("Test message " + k).build());
        }
        Log.i("KLIKE", "mail: " + n + " unread shown by " + c.getPackageName());
    }
}

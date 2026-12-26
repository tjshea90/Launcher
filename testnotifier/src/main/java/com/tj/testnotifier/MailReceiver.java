package com.tj.testnotifier;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * CI-only (SO2, emulator section so): notifications that arrive while the app is in the background, as a mail app shows new mail: {@code --ei n 3} messages in one group with its summary, on a channel that makes a sound;
 * {@code --ez silent true} on a silent channel instead (it then stands under Android 10's "Silent notifications" header); {@code --ez rows true}: every message is a row of its own (a panel longer than the screen). All of them can be cleared.
 */
public class MailReceiver extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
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
}

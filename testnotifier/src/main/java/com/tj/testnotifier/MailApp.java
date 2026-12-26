package com.tj.testnotifier;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

/**
 * CI-only (SO2, section so): how a mail app like Outlook most likely behaves (nothing of Outlook is in it, and what Outlook really does inside is not known): mail stays unread when its notification is swept away; what was already
 * shown is only known in the running process, so a process that starts shows all unread mail again a moment later. On Tj's tablet Outlook's notification came back 4 s after "Clear all" with the Wi-Fi off.
 * Does nothing unless {@link MailReceiver} was told {@code --ez outlook true}.
 */
public class MailApp extends Application {
    static int shown = 0;
    @Override public void onCreate() {
        super.onCreate();
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            int unread = getSharedPreferences("mail", MODE_PRIVATE).getInt("unread", 0);
            if (unread <= shown) return;
            Log.i("KLIKE", "mail: the app was started again and shows its " + unread + " unread again");
            MailReceiver.show(this, unread);
        }, 1200);
    }
}

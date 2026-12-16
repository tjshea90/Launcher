package com.tj.solitairehost;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

/**
 * HS11: the launcher asks (the owner went to Quickstep, or the switch was flipped): close every task this app holds, Solitaire's screens with it, and take it out of Recents.
 * Android only lets an app remove ITS OWN tasks, which is why this lives here. Only the launcher (same key) can send it. The result code is how many were closed.
 */
public class CloseReceiver extends BroadcastReceiver {
    private static final String TAG = "TjSolHelper";

    @Override
    public void onReceive(Context c, Intent intent) {
        int n = 0;
        try {
            if (intent == null || !Proto.ACTION_CLOSE.equals(intent.getAction())) return;
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                for (ActivityManager.AppTask t : am.getAppTasks()) {
                    try {
                        ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                        ComponentName base = info == null || info.baseIntent == null ? null : info.baseIntent.getComponent();
                        if (!Proto.isHostTask(base, c.getPackageName())) continue;
                        t.finishAndRemoveTask();
                        n++;
                    } catch (Throwable e) { Log.e(TAG, "one task failed", e); }   // the task went away meanwhile
                }
            }
            Log.i(TAG, "close (" + intent.getStringExtra("why") + "): " + n);
        } catch (Throwable t) { Log.e(TAG, "close failed", t); }
        finally { if (isOrderedBroadcast()) setResultCode(n); }
    }
}

package com.tj.solitairehost;

import android.app.ActivityManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.util.Log;

/**
 * HS11: the launcher asks (the owner went to Quickstep, or the switch was flipped): close every task this app holds, Solitaire's screens with it, and take it out of Recents.
 * Android only lets an app remove ITS OWN tasks, which is why this lives here. Only the launcher (same key) can send it. The result code is how many were closed.
 */
public class CloseReceiver extends BroadcastReceiver {
    private static final String TAG = "TjSolHelper";

    @Override
    public void onReceive(Context c, Intent intent) {
        int n = 0, kept = 0;
        String last = null;
        try {
            if (intent == null || !Proto.ACTION_CLOSE.equals(intent.getAction())) return;
            long at = intent.getLongExtra(Proto.EXTRA_AT, 0), now = System.currentTimeMillis();
            SharedPreferences p = HostActivity.prefs(c);
            last = p.getString("status", null);
            ActivityManager am = (ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE);
            if (am != null) {
                for (ActivityManager.AppTask t : am.getAppTasks()) {
                    try {
                        ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                        ComponentName base = info == null || info.baseIntent == null ? null : info.baseIntent.getComponent();
                        if (!Proto.isHostTask(base, c.getPackageName())) continue;
                        if (!Proto.closeWanted(at, now, p.getLong("t" + info.id, 0))) { kept++; continue; }   // review 4: a late ask, or a Solitaire started after it
                        t.finishAndRemoveTask();
                        p.edit().remove("t" + info.id).apply();
                        n++;
                    } catch (Throwable e) { Log.e(TAG, "one task failed", e); }   // the task went away meanwhile
                }
            }
            Log.i(TAG, "close (" + intent.getStringExtra("why") + "): " + n + (kept > 0 ? ", kept " + kept + " (asked " + (now - at) + " ms ago or started after the ask)" : ""));
        } catch (Throwable t) { Log.e(TAG, "close failed", t); }
        finally { if (isOrderedBroadcast()) { setResultCode(n); setResultData(last); } }
    }
}

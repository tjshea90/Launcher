package com.tj.launcher;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;

/**
 * HS10: the invisible first screen of the task that holds Solitaire when "Keep Solitaire out of the unlocked launcher" is ON (see {@link SolHost}).
 * It starts Solitaire's start screen WITHOUT a new task, so Solitaire lives in this task, which our app may close (and take out of Recents) at the handshake.
 * It names the task after Solitaire (label and icon), so Recents in the custom launcher still shows Solitaire's card.
 * When Solitaire is left (Back), this screen comes up again and closes the task at once.
 */
public class SolHostActivity extends Activity {
    private static final String TAG = "TjSolHost";

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        overridePendingTransition(0, 0);
        if (saved != null) { finishAndRemoveTask(); return; }   // re-created after our process died: Solitaire is no longer above us (else we would not be shown)
        Intent in = getIntent();
        String pkg = in == null ? null : in.getStringExtra(SolHost.EXTRA_PKG);
        String cls = in == null ? null : in.getStringExtra(SolHost.EXTRA_CLS);
        if (pkg == null || cls == null) { finishAndRemoveTask(); return; }
        ComponentName cn = new ComponentName(pkg, cls);
        nameTaskAfter(cn);
        Intent sol = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn);   // no FLAG_ACTIVITY_NEW_TASK: Solitaire's screen goes into THIS task
        if (in.getBooleanExtra(SolHost.EXTRA_NO_ANIM, false)) sol.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        try {
            startActivity(sol);
            overridePendingTransition(0, 0);
            Log.i(TAG, "Solitaire started inside the host task " + getTaskId());
        } catch (Throwable t) {
            Log.e(TAG, "Solitaire could not be started in the host", t);
            SolHost.status(this, "Solitaire could not be started inside the hosted task: " + t.getClass().getSimpleName());
            finishAndRemoveTask();
            return;
        }
        getWindow().getDecorView().postDelayed(new Runnable() { @Override public void run() { checkStayed(); } }, 1500);
    }

    /** Solitaire left (Back, or it finished itself): nothing is left to hold, so the task goes too (no empty card in Recents). */
    @Override
    protected void onRestart() {
        super.onRestart();
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
    }

    /** One check, for Launcher control's status line: did Solitaire's screen stay in this task? (an app that opens its own task cannot be kept out) */
    private void checkStayed() {
        try {
            if (isFinishing() || isDestroyed()) return;
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            if (am == null) return;
            for (ActivityManager.AppTask t : am.getAppTasks()) {
                ActivityManager.RecentTaskInfo info = t.getTaskInfo();
                if (info == null || info.id != getTaskId()) continue;
                ComponentName top = info.topActivity;
                boolean stayed = top != null && !getPackageName().equals(top.getPackageName());
                SolHost.status(this, stayed ? "Solitaire is running inside the hosted task (it will be closed at the handshake)"
                        : "Solitaire opened in its own task, so it cannot be kept out; the earlier Recents clean-up still applies");
                if (!stayed) { finishAndRemoveTask(); overridePendingTransition(0, 0); }   // AH9 F10: an empty screen that takes touches would stay; the Solitaire helper app does the same
                return;
            }
        } catch (Throwable t) { Log.e(TAG, "check failed", t); }
    }

    private void nameTaskAfter(ComponentName cn) {
        try {
            PackageManager pm = getPackageManager();
            ActivityInfo ai = pm.getActivityInfo(cn, 0);
            String label = String.valueOf(ai.loadLabel(pm));
            Bitmap icon = toBitmap(ai.loadIcon(pm));
            setTaskDescription(new ActivityManager.TaskDescription(label, icon));
        } catch (Throwable t) { Log.e(TAG, "task name failed", t); }
    }

    private static Bitmap toBitmap(Drawable d) {
        if (d == null) return null;
        if (d instanceof BitmapDrawable && ((BitmapDrawable) d).getBitmap() != null) return ((BitmapDrawable) d).getBitmap();
        int w = Math.max(1, Math.min(192, d.getIntrinsicWidth() > 0 ? d.getIntrinsicWidth() : 96));
        int h = Math.max(1, Math.min(192, d.getIntrinsicHeight() > 0 ? d.getIntrinsicHeight() : 96));
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        d.setBounds(0, 0, w, h);
        d.draw(cv);
        return b;
    }
}

package com.tj.solitairehost;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;

/**
 * HS11: the invisible first screen of the task that holds Solitaire (the launcher's HS10 SolHostActivity, moved into this app so the Recents card reads "Solitaire").
 * It starts Solitaire's start screen WITHOUT a new task, so Solitaire lives in this task, which this app closes when the launcher asks ({@link CloseReceiver}).
 * The task is named with THIS app's own label ("Solitaire"): Recents writes "<app label> <task label>" and only one word when the two are the same.
 * When Solitaire is left (Back), this screen comes up again and closes the task at once.
 */
public class HostActivity extends Activity {
    private static final String TAG = "TjSolHelper";

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        overridePendingTransition(0, 0);
        if (saved != null) { finishAndRemoveTask(); return; }   // re-created after our process died: Solitaire is no longer above us (else we would not be shown)
        Intent in = getIntent();
        String pkg = in == null ? null : in.getStringExtra(Proto.EXTRA_PKG);
        String cls = in == null ? null : in.getStringExtra(Proto.EXTRA_CLS);
        if (!Proto.startable(pkg, cls, getPackageName())) { finishAndRemoveTask(); return; }
        ComponentName cn = new ComponentName(pkg, cls);
        noteCreated(this, getTaskId());
        nameTask(cn);
        Intent sol = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn);   // no FLAG_ACTIVITY_NEW_TASK: Solitaire's screen goes into THIS task
        if (in.getBooleanExtra(Proto.EXTRA_NO_ANIM, false)) sol.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        try {
            startActivity(sol);
            overridePendingTransition(0, 0);
            Log.i(TAG, "Solitaire started inside the helper task " + getTaskId());
        } catch (Throwable t) {
            Log.e(TAG, "Solitaire could not be started in the helper", t);
            status(this, "the Solitaire helper could not start Solitaire: " + t.getClass().getSimpleName());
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
                if (stayed) { status(this, "Solitaire is running inside the Solitaire helper's task (it will be closed at the handshake)"); return; }
                // review 2: nothing of Solitaire's is above this screen. Either Android refused the start without an error (this invisible full-screen window would sit on top,
                // taking touches) or Solitaire went to its own task (this task is an empty card). Either way the task goes now.
                status(this, hasWindowFocus() ? "Solitaire could not be started inside the Solitaire helper's task, so the empty helper screen was closed"
                        : "Solitaire opened in its own task, so it cannot be kept out; the empty helper task was closed (the earlier Recents clean-up still applies)");
                finishAndRemoveTask();
                overridePendingTransition(0, 0);
                return;
            }
        } catch (Throwable t) { Log.e(TAG, "check failed", t); }
    }

    /** The task's Recents name is this app's own label (so the card reads one word, "Solitaire"); the icon is Solitaire's own. */
    private void nameTask(ComponentName cn) {
        try {
            PackageManager pm = getPackageManager();
            String label = String.valueOf(getApplicationInfo().loadLabel(pm));
            Bitmap icon = null;
            try { icon = toBitmap(pm.getActivityInfo(cn, 0).loadIcon(pm)); } catch (Throwable t) { Log.e(TAG, "icon failed", t); }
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

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("helper", Context.MODE_PRIVATE); }

    /** The last status line, kept for the launcher: the next CLOSE answer carries it back (review 1: no broadcast of our own, so this app requests no permission). Never throws. */
    static void status(Context c, String line) {
        Log.i(TAG, line);
        try { prefs(c).edit().putString("status", line).apply(); } catch (Throwable t) { Log.e(TAG, "status failed", t); }
    }

    /** Review 4: when this task was made (wall clock), so a late CLOSE ask leaves a Solitaire that was started after it. Written before Solitaire starts. Never throws. */
    static void noteCreated(Context c, int taskId) {
        try {
            SharedPreferences p = prefs(c);
            long now = System.currentTimeMillis();
            SharedPreferences.Editor e = p.edit();
            for (java.util.Map.Entry<String, ?> en : p.getAll().entrySet()) if (Proto.staleStamp(en.getKey(), en.getValue(), now)) e.remove(en.getKey());   // stamps of tasks that were never closed by the ask
            e.putLong("t" + taskId, now).apply();   // in-memory at once (CloseReceiver runs in this process); no fsync before Solitaire starts
        } catch (Throwable t) { Log.e(TAG, "note failed", t); }
    }
}

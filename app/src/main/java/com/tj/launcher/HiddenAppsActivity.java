package com.tj.launcher;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

/**
 * Chooses which apps the CUSTOM launcher shows. Reachable only while the stock launcher (Quickstep) is on (Tj: "settings ... only visible and accessible when the quickstep launcher is on").
 * Checked = shown in the custom drawer and its search. Apps installed after the first run start unchecked ("new") until Tj checks them.
 *
 * G3 (CG1B, Tj 2026-12-02 "if anything in the launcher can be improved ... do it"): the look is unchanged, the work is not on the main thread any more. The app list (package, label, the
 * person's choice) is built on one worker, and an icon is loaded only for a row that is on screen (a small cache keeps about three screens). Before, the label AND the adaptive icon of every
 * launcher app (60 to 100 on the tablet) were decoded in onCreate before the first frame, and every decoded icon stayed in memory while the screen lived.
 */
public class HiddenAppsActivity extends Activity {
    private static final class Row { String pkg; String label; ResolveInfo ri; }

    private final List<Row> rows = new ArrayList<>();
    private Set<String> shown = new HashSet<>();
    private boolean loaded = false;
    /** One worker: first the list build, then the icons in the order the rows asked for them. It ends with the screen. */
    private ExecutorService bg;
    private final Handler ui = new Handler(Looper.getMainLooper());
    /** About three screens (a row is 76 dp): a row scrolled back to is loaded again. LruCache is thread-safe (the worker fills it, the main thread reads it). */
    private final LruCache<String, Drawable> icons = new LruCache<>(24);

    private String summary() {
        if (!loaded) return "Apps shown in the custom launcher\nLoading the list ...";
        return "Apps shown in the custom launcher\nSwitch ON = shown in the drawer and its search (" + shown.size() + " of " + rows.size() + " shown). Newly installed apps start OFF until you switch them on.";
    }

    private void setAll(boolean on) {
        java.util.List<String> changed = new java.util.ArrayList<>();
        for (Row r : rows) {
            if (on == shown.contains(r.pkg)) continue;
            if (on) shown.add(r.pkg); else shown.remove(r.pkg);
            changed.add(r.pkg);
        }
        HiddenApps.setShownAll(this, changed, on);   // DS1 G2: one commit for the whole list, not one per app
        if (!Unified.unlockedHome(this)) HiddenApps.reloadLauncherIfPresent(this);   // CV1: the unlocked profile shows every app whatever is chosen here; the custom profile is rebuilt when the mode flips back
    }

    @Override protected void onResume() { super.onResume(); if (Mode.isCustom(this)) { finish(); return; } RecentsGuard.excludeOurTasks(this); RecentsGuard.describeAsTarget(this); }

    @Override protected void onDestroy() {
        super.onDestroy();
        if (bg != null) bg.shutdownNow();   // the worker ends with the screen (a queued icon is simply not loaded)
        ui.removeCallbacksAndMessages(null);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Mode.isCustom(this)) { finish(); return; }   // locked into the custom launcher: this screen only exists in Quickstep mode
        bg = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override public Thread newThread(Runnable r) { Thread t = new Thread(r, "tj-hidden-ui"); t.setPriority(Thread.NORM_PRIORITY - 1); return t; }
        });

        final float dp = getResources().getDisplayMetrics().density;
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.WHITE);
        final TextView head = new TextView(this);
        head.setTextColor(Color.DKGRAY);
        head.setTextSize(14);
        head.setPadding((int) (16 * dp), (int) (28 * dp), (int) (16 * dp), (int) (8 * dp));
        root.addView(head);
        // O2 (Tj 2026-11-04): "kind of hard to press the check boxes ... a larger toggle that is easy to press next to each app": the WHOLE row is the button, with a big switch at the right.
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding((int) (12 * dp), 0, (int) (12 * dp), (int) (8 * dp));
        final android.widget.Button all = new android.widget.Button(this);
        all.setText("Show all"); all.setAllCaps(false);
        final android.widget.Button none = new android.widget.Button(this);
        none.setText("Hide all"); none.setAllCaps(false);
        all.setEnabled(false); none.setEnabled(false);   // until the list is built (a few hundred ms at most)
        bar.addView(all, new LinearLayout.LayoutParams(0, (int) (52 * dp), 1f));
        bar.addView(none, new LinearLayout.LayoutParams(0, (int) (52 * dp), 1f));
        root.addView(bar);
        final ListView list = new ListView(this);
        final BaseAdapter adapter = new BaseAdapter() {
            @Override public int getCount() { return rows.size(); }
            @Override public Object getItem(int i) { return rows.get(i); }
            @Override public long getItemId(int i) { return i; }
            @Override public View getView(int i, View v, ViewGroup parent) {
                final Row r = rows.get(i);
                final LinearLayout row;
                final ImageView iv;
                final TextView tv;
                final android.widget.Switch sw;
                if (v instanceof LinearLayout && v.getTag() instanceof View[]) {   // a row that scrolled off is reused: no new view tree per scroll step
                    row = (LinearLayout) v;
                    View[] parts = (View[]) v.getTag();
                    iv = (ImageView) parts[0]; tv = (TextView) parts[1]; sw = (android.widget.Switch) parts[2];
                } else {
                    row = new LinearLayout(HiddenAppsActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setMinimumHeight((int) (76 * dp));
                    row.setPadding((int) (16 * dp), (int) (8 * dp), (int) (16 * dp), (int) (8 * dp));
                    iv = new ImageView(HiddenAppsActivity.this);
                    row.addView(iv, new LinearLayout.LayoutParams((int) (44 * dp), (int) (44 * dp)));
                    tv = new TextView(HiddenAppsActivity.this);
                    tv.setTextSize(18);
                    tv.setTextColor(Color.BLACK);
                    tv.setPadding((int) (16 * dp), 0, (int) (8 * dp), 0);
                    row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    sw = new android.widget.Switch(HiddenAppsActivity.this);
                    sw.setScaleX(1.6f); sw.setScaleY(1.6f);          // a big, easy target
                    sw.setClickable(false);                           // the whole row takes the tap
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.rightMargin = (int) (14 * dp);
                    row.addView(sw, lp);
                    row.setTag(new View[] { iv, tv, sw });
                }
                tv.setText(r.label);
                sw.setChecked(shown.contains(r.pkg));
                sw.jumpDrawablesToCurrentState();   // a reused switch shows its row's state at once (no thumb sliding while scrolling)
                bindIcon(iv, r);
                row.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View view) {
                        boolean on = !shown.contains(r.pkg);
                        if (on) shown.add(r.pkg); else shown.remove(r.pkg);
                        sw.setChecked(on);
                        HiddenApps.setShown(HiddenAppsActivity.this, r.pkg, on);
                        if (!Unified.unlockedHome(HiddenAppsActivity.this)) HiddenApps.reloadLauncherIfPresent(HiddenAppsActivity.this);   // CV1
                        head.setText(summary());
                    }
                });
                return row;
            }
        };
        list.setAdapter(adapter);
        head.setText(summary());
        all.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { setAll(true); adapter.notifyDataSetChanged(); head.setText(summary()); } });
        none.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { setAll(false); adapter.notifyDataSetChanged(); head.setText(summary()); } });
        root.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        // the list itself: package, label and the custom choice, on the worker; the main thread only swaps the finished list in
        final PackageManager pm = getPackageManager();
        final String self = getPackageName();
        final Context app = getApplicationContext();
        bg.execute(new Runnable() {
            @Override public void run() {
                try {
                    final List<Row> built = new ArrayList<>();
                    Set<String> seen = new HashSet<>();
                    for (ResolveInfo ri : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)) {
                        String pkg = ri.activityInfo.packageName;
                        if (pkg.equals(self) || !seen.add(pkg)) continue;
                        Row r = new Row();
                        r.pkg = pkg; r.label = String.valueOf(ri.loadLabel(pm)); r.ri = ri;
                        built.add(r);
                    }
                    Collections.sort(built, new Comparator<Row>() { @Override public int compare(Row a, Row c) { return a.label.compareToIgnoreCase(c.label); } });
                    final Set<String> on = new HashSet<>();
                    for (Row r : built) if (HiddenApps.isPackageShownInCustom(app, r.pkg)) on.add(r.pkg);   // CV1 review: the custom choice, not the unlocked profile's "everything"
                    ui.post(new Runnable() {
                        @Override public void run() {
                            if (isDestroyed()) return;
                            rows.clear(); rows.addAll(built);
                            shown = on;
                            loaded = true;
                            all.setEnabled(true); none.setEnabled(true);
                            head.setText(summary());
                            adapter.notifyDataSetChanged();
                        }
                    });
                } catch (Throwable t) {
                    android.util.Log.e("TjHidden", "building the list failed", t);
                    ui.post(new Runnable() { @Override public void run() { if (!isDestroyed()) head.setText("Apps shown in the custom launcher\nThe list could not be loaded. Go back and open this screen again."); } });
                }
            }
        });
    }

    /** The icon of a row: from the cache at once, else loaded on the worker and put in when it is still the same row (a reused view may have moved on). */
    private void bindIcon(final ImageView iv, final Row r) {
        iv.setTag(r.pkg);
        Drawable d = icons.get(r.pkg);
        if (d != null) { iv.setImageDrawable(d); return; }
        iv.setImageDrawable(null);
        final PackageManager pm = getPackageManager();
        try {
            bg.execute(new Runnable() {
                @Override public void run() {
                    if (!r.pkg.equals(iv.getTag())) return;   // scrolled past before its turn: not worth loading
                    Drawable icon = icons.get(r.pkg);          // LruCache is thread-safe: a row scrolled off and back must not decode the same icon again
                    if (icon == null) {
                        try { icon = r.ri.loadIcon(pm); } catch (Throwable t) { android.util.Log.w("TjHidden", "icon of " + r.pkg + " failed", t); icon = pm.getDefaultActivityIcon(); }
                        icons.put(r.pkg, icon);
                    }
                    final Drawable shownIcon = icon;
                    ui.post(new Runnable() {
                        @Override public void run() {
                            if (isDestroyed()) return;
                            if (r.pkg.equals(iv.getTag())) iv.setImageDrawable(shownIcon);
                        }
                    });
                }
            });
        } catch (Throwable t) { /* the worker is gone (screen closed): nothing to load */ }
    }
}

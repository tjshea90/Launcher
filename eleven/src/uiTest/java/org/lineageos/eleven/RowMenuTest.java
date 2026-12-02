package org.lineageos.eleven;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.viewpager.widget.ViewPager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.HomeActivity;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowAlertDialog;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

/**
 * TASKS DJ1b: the overflow menu on the rows of Artists, Albums, Songs and Playlists: EVERY entry
 * is chosen through the real popup (Play, Play next, Play album, Add to queue, Add to playlist,
 * More by artist, Use as ringtone, Rename, Delete ...).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class RowMenuTest {

    private Application mApp;

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        FakeMediaProvider.seedLibrary();
        FakeMediaProvider.PLAYLISTS.add(new Object[]{7L, "Road trip"});
        FakeMediaProvider.MEMBERS.add(new Object[]{30L, "Song 1", "Alpha Band", 20L, "Album 1", 180000L, 2000});
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(mApp).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.WRITE_SETTINGS);
    }

    private static void settle() {
        final long end = System.currentTimeMillis() + 1200;
        while (System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper();
            try {
                Thread.sleep(30);
            } catch (final InterruptedException ignored) {
                return;
            }
        }
        ShadowLooper.idleMainLooper();
    }

    private static void layoutAll(View v) {
        if (v instanceof RecyclerView) {
            v.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.EXACTLY));
            v.layout(0, 0, 1000, 2000);
        }
        if (v instanceof ViewGroup) {
            final ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) layoutAll(g.getChildAt(i));
        }
    }

    private static View firstMenuButton(View v) {
        final View b = v.findViewById(R.id.popup_menu_button);
        if (b != null) return b;
        return null;
    }

    private static ListView findList(View v) {
        if (v instanceof ListView) return (ListView) v;
        if (v instanceof ViewGroup) {
            final ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                final ListView l = findList(g.getChildAt(i));
                if (l != null) return l;
            }
        }
        return null;
    }

    /** The list of the popup menu that is open right now (a PopupWindow has its own window root). */
    private static ListView openPopupList() throws Exception {
        final Class<?> g = Class.forName("android.view.WindowManagerGlobal");
        final Object inst = g.getMethod("getInstance").invoke(null);
        final String[] names = (String[]) g.getMethod("getViewRootNames").invoke(inst);
        for (int i = names.length - 1; i >= 0; i--) {
            final View root = (View) g.getMethod("getRootView", String.class).invoke(inst, names[i]);
            final ListView l = root == null ? null : findList(root);
            if (l != null && l.getAdapter() != null && l.getAdapter().getCount() > 0
                    && l.getAdapter().getItem(0) instanceof android.view.MenuItem) {
                return l;
            }
        }
        return null;
    }

    private static Fragment tab(HomeActivity a, Class<?> cls) {
        for (Fragment f : a.getTopFragment().getChildFragmentManager().getFragments()) {
            if (cls.isInstance(f)) return f;
        }
        return null;
    }

    private void everyEntry(Class<?> fragmentClass, int pageIdx) throws Exception {
        final int[] entries = {0};
        final ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(mApp, HomeActivity.class));
        try {
            settle();
            sc.onActivity(a -> ((ViewPager) a.findViewById(R.id.fragment_home_phone_pager)).setCurrentItem(pageIdx, false));
            settle();
            // how many entries has the menu of the first row?
            for (int k = 0; k < 12; k++) {
                final int pick = k;
                final boolean[] last = {false};
                final Exception[] err = {null};
                sc.onActivity(a -> {
                    try {
                        final Fragment f = tab(a, fragmentClass);
                        assertNotNull("tab fragment " + fragmentClass.getSimpleName(), f);
                        layoutAll(f.getView());
                        final View btn = firstMenuButton(f.getView());
                        assertNotNull("a row with an overflow button in " + fragmentClass.getSimpleName(), btn);
                        btn.performClick();
                        ShadowLooper.idleMainLooper();
                        final ListView list = openPopupList();
                        assertNotNull("popup list opened", list);
                        final int count = list.getAdapter().getCount();
                        if (pick >= count) {
                            last[0] = true;
                            list.setSelection(0);
                            a.dispatchKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_BACK));
                            return;
                        }
                        list.performItemClick(list.getChildAt(pick), pick, list.getAdapter().getItemId(pick));
                        entries[0]++;
                    } catch (final Exception e) {
                        err[0] = e;
                    }
                });
                if (err[0] != null) throw err[0];
                settle();
                // dialogs a menu entry opened: confirm them like a user would
                sc.onActivity(a -> {
                    final android.app.AlertDialog d = ShadowAlertDialog.getLatestAlertDialog();
                    if (d != null && d.isShowing()) {
                        final android.widget.Button pos = d.getButton(android.content.DialogInterface.BUTTON_POSITIVE);
                        if (pos != null && pos.isEnabled()) pos.performClick();
                        else d.dismiss();
                    }
                    for (Fragment fr : a.getSupportFragmentManager().getFragments()) {
                        dismissDialogs(fr);
                    }
                });
                settle();
                if (last[0]) break;
            }
            sc.onActivity(a -> assertFalse("app still running", a.isFinishing()));
        } finally {
            sc.close();
        }
        assertTrue("entries chosen: " + entries[0], entries[0] >= 2);
    }

    private static void dismissDialogs(Fragment f) {
        if (f instanceof androidx.fragment.app.DialogFragment) {
            final android.app.Dialog d = ((androidx.fragment.app.DialogFragment) f).getDialog();
            if (d instanceof android.app.AlertDialog) {
                final android.widget.Button pos = ((android.app.AlertDialog) d).getButton(android.content.DialogInterface.BUTTON_POSITIVE);
                if (pos != null && pos.isEnabled()) pos.performClick();
            }
        }
        for (Fragment c : f.getChildFragmentManager().getFragments()) dismissDialogs(c);
    }

    @Test
    public void zzDebugAlbumTab() throws Exception {
        final ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(mApp, HomeActivity.class));
        settle();
        sc.onActivity(a -> ((ViewPager) a.findViewById(R.id.fragment_home_phone_pager)).setCurrentItem(1, false));
        settle(); settle();
        sc.onActivity(a -> {
            final Fragment f = tab(a, org.lineageos.eleven.ui.fragments.AlbumFragment.class);
            layoutAll(f.getView());
            final StringBuilder sb = new StringBuilder("ALBUMDEBUG ");
            sb.append("view=").append(f.getView()).append(" ");
            final List<RecyclerView> rv = new ArrayList<>();
            collect(f.getView(), rv);
            for (RecyclerView r : rv) sb.append("rv children=").append(r.getChildCount()).append(" items=").append(r.getAdapter() == null ? -1 : r.getAdapter().getItemCount()).append(" lm=").append(r.getLayoutManager()).append(" size=").append(r.getWidth()).append("x").append(r.getHeight());
            System.out.println(sb);
            throw new AssertionError(sb.toString());
        });
    }

    private static void collect(View v, List<RecyclerView> out) {
        if (v instanceof RecyclerView) out.add((RecyclerView) v);
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) collect(((ViewGroup) v).getChildAt(i), out);
    }

    @Test
    public void artistRowMenuEntriesWork() throws Exception {
        everyEntry(org.lineageos.eleven.ui.fragments.ArtistFragment.class, 0);
    }

    @Test
    public void albumRowMenuEntriesWork() throws Exception {
        everyEntry(org.lineageos.eleven.ui.fragments.AlbumFragment.class, 1);
    }

    @Test
    public void songRowMenuEntriesWork() throws Exception {
        everyEntry(org.lineageos.eleven.ui.fragments.SongFragment.class, 2);
    }

    @Test
    public void playlistRowMenuEntriesWork() throws Exception {
        everyEntry(org.lineageos.eleven.ui.fragments.PlaylistFragment.class, 3);
    }
}

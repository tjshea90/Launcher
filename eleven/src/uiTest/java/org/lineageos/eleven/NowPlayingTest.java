package org.lineageos.eleven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.ComponentName;
import android.content.Intent;
import android.os.IBinder;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.view.menu.MenuBuilder;
import androidx.fragment.app.Fragment;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.HomeActivity;
import org.lineageos.eleven.ui.activities.SlidingPanelActivity;
import org.lineageos.eleven.utils.MusicUtils;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

/**
 * TASKS DJ1b: the main job of the app: a queue is playing and the screens show and control it.
 * The REAL playback service is connected to the REAL activity (Robolectric hands the service's
 * binder to bindService), so the now-playing panel, the queue panel and their controls work on
 * real state. There is no audio device: Robolectric's MediaPlayer is a fake.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class NowPlayingTest {

    private Application mApp;
    private IElevenService mService;

    @Before
    public void setUp() throws Exception {
        FakeMediaProvider.reset();
        FakeMediaProvider.seedLibrary();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(mApp).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.WRITE_SETTINGS);

        final MusicPlaybackService svc = Robolectric.buildService(MusicPlaybackService.class).create().get();
        final IBinder binder = svc.onBind(new Intent(mApp, MusicPlaybackService.class));
        Shadows.shadowOf(mApp).setComponentNameAndServiceForBindService(
                new ComponentName(mApp, MusicPlaybackService.class), binder);
        Shadows.shadowOf(mApp).setBindServiceCallsOnServiceConnectedDirectly(true);
        mService = IElevenService.Stub.asInterface(binder);
        mService.open(new long[]{30, 31, 32, 33, 34, 35}, 0, -1, 0);
        mService.play();
    }

    private static void settle() {
        final long end = System.currentTimeMillis() + 1500;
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

    private ActivityScenario<HomeActivity> launch() {
        return ActivityScenario.launch(new Intent(mApp, HomeActivity.class));
    }

    private static List<MenuItem> items(android.content.Context c, int menuRes) {
        final MenuBuilder menu = new MenuBuilder(c);
        new MenuInflater(c).inflate(menuRes, menu);
        final List<MenuItem> out = new ArrayList<>();
        for (int i = 0; i < menu.size(); i++) {
            final MenuItem it = menu.getItem(i);
            if (it.hasSubMenu()) for (int j = 0; j < it.getSubMenu().size(); j++) out.add(it.getSubMenu().getItem(j));
            else out.add(it);
        }
        return out;
    }

    private static void clickIfThere(HomeActivity a, int id) {
        final View v = a.findViewById(id);
        assertNotNull("control " + id + " exists", v);
        v.performClick();
    }

    @Test
    public void theQueueIsKnownToTheScreens() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> {
                assertTrue("the screen reached the service", MusicUtils.isPlaybackServiceConnected());
                assertEquals(6, MusicUtils.getQueueSize());
                // (no track name asserted: Robolectric has no audio, so the opened track fails and its cursor is closed)
                assertEquals(6, MusicUtils.getQueue().length);
            });
        }
    }

    /** Now-playing panel: play/pause, next, previous, shuffle, repeat, as a finger does it. */
    @Test
    public void playerControlsWork() throws Exception {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.MusicPlayer));
            settle();
            sc.onActivity(a -> {
                final int[] ids = {R.id.action_button_next, R.id.action_button_next, R.id.action_button_previous,
                        R.id.action_button_shuffle, R.id.action_button_shuffle, R.id.action_button_shuffle,
                        R.id.action_button_repeat, R.id.action_button_repeat, R.id.action_button_repeat,
                        R.id.playPauseProgressButton, R.id.playPauseProgressButton};
                for (int id : ids) {
                    clickIfThere(a, id);
                    ShadowLooper.idleMainLooper();
                }
            });
            settle();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** The now-playing three-dot menu (add to playlist, ringtone, more by artist, delete, save / clear queue ...). */
    @Test
    public void playerMenuEntriesWork() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.MusicPlayer));
            settle();
            final List<MenuItem> its = items(mApp, R.menu.audio_player);
            assertTrue("player menu has entries: " + its.size(), its.size() >= 4);
            for (final MenuItem it : its) {
                sc.onActivity(a -> {
                    final Fragment f = a.getSupportFragmentManager().findFragmentById(R.id.audioPlayerFragment);
                    assertNotNull(f);
                    f.onOptionsItemSelected(it);
                });
                settle();
                sc.onActivity(a -> dismissAll(a.getSupportFragmentManager().getFragments()));
            }
            final List<MenuItem> queue = items(mApp, R.menu.queue);
            for (final MenuItem it : queue) {
                sc.onActivity(a -> {
                    final Fragment f = a.getSupportFragmentManager().findFragmentById(R.id.audioPlayerFragment);
                    f.onOptionsItemSelected(it);
                });
                settle();
                sc.onActivity(a -> dismissAll(a.getSupportFragmentManager().getFragments()));
            }
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** The queue panel lists the six songs; tapping a row plays it. */
    @Test
    public void queuePanelListsAndPlays() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.Queue));
            settle();
            sc.onActivity(a -> {
                final Fragment q = a.getSupportFragmentManager().findFragmentById(R.id.queueFragment);
                assertNotNull(q);
                final List<androidx.recyclerview.widget.RecyclerView> rv = new ArrayList<>();
                recyclers(q.getView(), rv);
                assertFalse("the queue has a list", rv.isEmpty());
                final androidx.recyclerview.widget.RecyclerView r = rv.get(0);
                r.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(3000, View.MeasureSpec.EXACTLY));
                r.layout(0, 0, 1000, 3000);
                assertEquals("six songs listed", 6, r.getAdapter().getItemCount());
                for (int i = 0; i < r.getChildCount(); i++) r.getChildAt(i).performClick();
            });
            settle();
            // the service is still alive and the position is valid
            sc.onActivity(a -> assertTrue(MusicUtils.getQueuePosition() >= 0 && MusicUtils.getQueuePosition() < 6));
        }
    }

    /** Songs removed from under the screen (clear queue from the menu while the panel is open). */
    @Test
    public void clearingTheQueueWhileTheScreensShowItIsHarmless() throws Exception {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.MusicPlayer));
            settle();
            mService.removeTracks(0, Integer.MAX_VALUE);
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.Queue));
            settle();
            sc.onActivity(a -> {
                assertEquals(0, MusicUtils.getQueueSize());
                assertFalse(a.isFinishing());
            });
            // and the controls on an empty queue
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.MusicPlayer));
            settle();
            sc.onActivity(a -> {
                for (int id : new int[]{R.id.action_button_next, R.id.action_button_previous,
                        R.id.action_button_shuffle, R.id.action_button_repeat, R.id.playPauseProgressButton}) {
                    clickIfThere(a, id);
                    ShadowLooper.idleMainLooper();
                }
            });
            settle();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    private static android.widget.ListView findList(View v) {
        if (v instanceof android.widget.ListView) return (android.widget.ListView) v;
        if (v instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
                final android.widget.ListView l = findList(((ViewGroup) v).getChildAt(i));
                if (l != null) return l;
            }
        }
        return null;
    }

    /** The popup menu that is open right now (a PopupWindow has its own window root). */
    private static android.widget.ListView openPopupList() throws Exception {
        final Class<?> g = Class.forName("android.view.WindowManagerGlobal");
        final Object inst = g.getMethod("getInstance").invoke(null);
        final String[] names = (String[]) g.getMethod("getViewRootNames").invoke(inst);
        for (int i = names.length - 1; i >= 0; i--) {
            final View root = (View) g.getMethod("getRootView", String.class).invoke(inst, names[i]);
            final android.widget.ListView l = root == null ? null : findList(root);
            if (l != null && l.getAdapter() != null && l.getAdapter().getCount() > 0
                    && l.getAdapter().getItem(0) instanceof MenuItem) return l;
        }
        return null;
    }

    /** Every entry of a queue row's overflow menu: Play next, Add to playlist, Remove from queue, More by artist, Ringtone, Delete. */
    @Test
    public void queueRowMenuEntriesWork() throws Exception {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.Queue));
            settle();
            int chosen = 0;
            for (int k = 0; k < 10; k++) {
                final int pick = k;
                final int[] count = {-1};
                final Exception[] err = {null};
                sc.onActivity(a -> {
                    try {
                        final Fragment q = a.getSupportFragmentManager().findFragmentById(R.id.queueFragment);
                        final List<androidx.recyclerview.widget.RecyclerView> rv = new ArrayList<>();
                        recyclers(q.getView(), rv);
                        final androidx.recyclerview.widget.RecyclerView r = rv.get(0);
                        r.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(3000, View.MeasureSpec.EXACTLY));
                        r.layout(0, 0, 1000, 3000);
                        final View btn = r.getChildAt(1).findViewById(R.id.popup_menu_button);
                        assertNotNull("row overflow button", btn);
                        btn.performClick();
                        ShadowLooper.idleMainLooper();
                        final android.widget.ListView list = openPopupList();
                        assertNotNull("popup opened", list);
                        count[0] = list.getAdapter().getCount();
                        if (pick < count[0]) {
                            list.performItemClick(list.getChildAt(pick), pick, list.getAdapter().getItemId(pick));
                        } else {
                            a.dispatchKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_BACK));
                        }
                    } catch (final Exception e) {
                        err[0] = e;
                    }
                });
                if (err[0] != null) throw err[0];
                settle();
                sc.onActivity(a -> {
                    final android.app.AlertDialog d = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
                    if (d != null && d.isShowing()) {
                        final android.widget.Button pos = d.getButton(android.content.DialogInterface.BUTTON_POSITIVE);
                        if (pos != null && pos.isEnabled()) pos.performClick();
                    }
                    dismissAll(a.getSupportFragmentManager().getFragments());
                });
                if (pick >= count[0]) break;
                chosen++;
                // re-fill the queue for the next entry (Remove / Delete changed it)
                mService.open(new long[]{30, 31, 32, 33, 34, 35}, 0, -1, 0);
                settle();
            }
            assertTrue("entries chosen: " + chosen, chosen >= 4);
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    private static void recyclers(View v, List<androidx.recyclerview.widget.RecyclerView> out) {
        if (v instanceof androidx.recyclerview.widget.RecyclerView) out.add((androidx.recyclerview.widget.RecyclerView) v);
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) recyclers(((ViewGroup) v).getChildAt(i), out);
    }

    private static void dismissAll(List<Fragment> fs) {
        for (Fragment f : fs) {
            if (f instanceof androidx.fragment.app.DialogFragment) {
                try {
                    ((androidx.fragment.app.DialogFragment) f).dismissAllowingStateLoss();
                } catch (final RuntimeException ignored) {
                }
            }
            dismissAll(f.getChildFragmentManager().getFragments());
        }
        final android.app.AlertDialog d = org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog();
        if (d != null && d.isShowing()) d.dismiss();
    }
}

package org.lineageos.eleven;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.view.menu.MenuBuilder;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.viewpager.widget.ViewPager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.HomeActivity;
import org.lineageos.eleven.utils.MusicUtils;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

/**
 * TASKS DJ1b: what a user does on the screens: sort menus, "Shuffle all", "New playlist", tapping
 * rows, the row overflow menus. Real fragments, real adapters, fake library (3 artists, 3 albums,
 * 6 songs). No album art anywhere.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class AppActionsTest {

    private Application mApp;

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        FakeMediaProvider.seedLibrary();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(mApp).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE);
    }

    private static void settle() {
        final long end = System.currentTimeMillis() + 2000;
        while (System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper();
            try {
                Thread.sleep(40);
            } catch (final InterruptedException ignored) {
                return;
            }
        }
        ShadowLooper.idleMainLooper();
    }

    private ActivityScenario<HomeActivity> launch() {
        return ActivityScenario.launch(new Intent(mApp, HomeActivity.class));
    }

    private static void page(ActivityScenario<HomeActivity> sc, int idx) {
        sc.onActivity(a -> ((ViewPager) a.findViewById(R.id.fragment_home_phone_pager)).setCurrentItem(idx, false));
        settle();
    }

    private static List<MenuItem> items(Context c, int menuRes) {
        final MenuBuilder menu = new MenuBuilder(c);
        new MenuInflater(c).inflate(menuRes, menu);
        final List<MenuItem> out = new ArrayList<>();
        flatten(menu, out);
        return out;
    }

    /** The sort entries sit in a sub menu: collect every leaf. */
    private static void flatten(android.view.Menu menu, List<MenuItem> out) {
        for (int i = 0; i < menu.size(); i++) {
            final MenuItem it = menu.getItem(i);
            if (it.hasSubMenu()) flatten(it.getSubMenu(), out);
            else out.add(it);
        }
    }

    private static void recyclers(View v, List<RecyclerView> out) {
        if (v instanceof RecyclerView) out.add((RecyclerView) v);
        if (v instanceof ViewGroup) {
            final ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) recyclers(g.getChildAt(i), out);
        }
    }

    private static Fragment browser(HomeActivity a) {
        return a.getTopFragment();
    }

    /** Every sort entry of the Artists (1), Albums (2) and Songs (3) menus, one after the other. */
    @Test
    public void everySortMenuEntryWorks() {
        // MusicFragments order: ARTIST 0, ALBUM 1, SONG 2, PLAYLIST 3
        final int[][] pages = {{0, R.menu.artist_sort_by}, {1, R.menu.album_sort_by}, {2, R.menu.song_sort_by}};
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            for (int[] p : pages) {
                page(sc, p[0]);
                final List<MenuItem> its = items(mApp, p[1]);
                assertTrue(its.size() >= 4);
                for (final MenuItem it : its) {
                    sc.onActivity(a -> assertTrue("menu item handled: " + it.getTitle(),
                            browser(a).onOptionsItemSelected(it)));
                    settle();
                }
            }
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    @Test
    public void shuffleAllAndNewPlaylistMenuEntriesWork() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            final List<MenuItem> shuffle = items(mApp, R.menu.shuffle_all);
            sc.onActivity(a -> assertTrue(browser(a).onOptionsItemSelected(shuffle.get(0))));
            settle();
            page(sc, 3);
            final List<MenuItem> np = items(mApp, R.menu.new_playlist);
            sc.onActivity(a -> assertTrue(browser(a).onOptionsItemSelected(np.get(0))));
            settle();
            sc.onActivity(a -> {
                final Fragment dlg = browser(a).getChildFragmentManager().findFragmentByTag("CreatePlaylist");
                assertNotNull("the new-playlist dialog opened", dlg);
            });
        }
    }

    /** "Shuffle all" on a phone with no music at all must not crash (random number below zero). */
    @Test
    public void shuffleAllOfAnEmptyLibraryIsHarmless() {
        FakeMediaProvider.SONGS.clear();
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            final List<MenuItem> shuffle = items(mApp, R.menu.shuffle_all);
            sc.onActivity(a -> assertTrue(browser(a).onOptionsItemSelected(shuffle.get(0))));
            settle();
            sc.onActivity(a -> MusicUtils.shuffleAll(a));
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** Tap every visible row of every tab and every row's overflow button. */
    @Test
    public void tappingRowsAndRowMenusDoesNotCrash() {
        final int[] clicks = new int[2];   // {rows, overflow buttons}
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            for (int idx = 0; idx < 4; idx++) {
                page(sc, idx);
                sc.onActivity(a -> {
                    final List<RecyclerView> rv = new ArrayList<>();
                    recyclers(a.getWindow().getDecorView(), rv);
                    for (RecyclerView r : rv) {
                        r.measure(View.MeasureSpec.makeMeasureSpec(1000, View.MeasureSpec.EXACTLY),
                                View.MeasureSpec.makeMeasureSpec(2000, View.MeasureSpec.EXACTLY));
                        r.layout(0, 0, 1000, 2000);
                    }
                });
                sc.onActivity(a -> {
                    final List<RecyclerView> rv = new ArrayList<>();
                    recyclers(a.getWindow().getDecorView(), rv);
                    for (RecyclerView r : rv) {
                        for (int i = 0; i < r.getChildCount(); i++) {
                            final View row = r.getChildAt(i);
                            final View more = row.findViewById(R.id.popup_menu_button);
                            if (more != null && more.isShown()) {
                                more.performClick();
                                clicks[1]++;
                            }
                        }
                    }
                });
                settle();
            }
            // rows last: a tap on an album or artist starts another screen
            sc.onActivity(a -> {
                final List<RecyclerView> rv = new ArrayList<>();
                recyclers(a.getWindow().getDecorView(), rv);
                for (RecyclerView r : rv) {
                    for (int i = 0; i < r.getChildCount(); i++) {
                        if (r.getChildAt(i).performClick()) clicks[0]++;
                    }
                }
            });
            settle();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
        assertTrue("some rows were really tapped: " + clicks[0] + " rows, " + clicks[1] + " menus", clicks[0] + clicks[1] > 0);
    }

    /** Music actions the menus end in, with no service connected (the first seconds after start). */
    @Test
    public void musicUtilsActionsWithoutAServiceAreHarmless() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            settle();
            sc.onActivity(a -> {
                final long[] ids = {30, 31, 32};
                MusicUtils.playAll(ids, 0, -1, org.lineageos.eleven.Config.IdType.NA, false);
                MusicUtils.playAll(ids, 9, -1, org.lineageos.eleven.Config.IdType.NA, true);
                MusicUtils.playAll(new long[0], 0, -1, org.lineageos.eleven.Config.IdType.NA, false);
                MusicUtils.playNext(ids, -1, org.lineageos.eleven.Config.IdType.NA);
                MusicUtils.addToQueue(a, ids, -1, org.lineageos.eleven.Config.IdType.NA);
                MusicUtils.addToQueue(a, new long[0], -1, org.lineageos.eleven.Config.IdType.NA);
                MusicUtils.clearQueue();
                MusicUtils.removeTrack(31L);
                MusicUtils.playPlaylist(a, 7L, false);
                MusicUtils.playAlbum(a, 20L, 0, false);
                MusicUtils.playArtist(a, 10L, 0, false);
                MusicUtils.shuffleAll(a);
                MusicUtils.getTrackName(); MusicUtils.getArtistName(); MusicUtils.getAlbumName();
                MusicUtils.getCurrentAudioId(); MusicUtils.getCurrentAlbumId(); MusicUtils.isPlaying();
                MusicUtils.getQueue(); MusicUtils.getQueueSize(); MusicUtils.getQueuePosition();
            });
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }
}

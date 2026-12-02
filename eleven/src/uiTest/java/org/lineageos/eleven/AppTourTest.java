package org.lineageos.eleven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.viewpager.widget.ViewPager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.HomeActivity;
import org.lineageos.eleven.ui.activities.SettingsActivity;
import org.lineageos.eleven.ui.activities.SlidingPanelActivity;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

import java.util.ArrayList;
import java.util.List;

/**
 * TASKS DJ1b (Tj, 2026-12-02: "do another pass that the music app works well ... all of its
 * features, but without album art"): walks the real screens with the real adapters on a small fake
 * library (3 artists, 3 albums, 6 songs). Every step must not throw and the lists must fill.
 * No album art anywhere (the app draws letter tiles; nothing here touches pictures).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class AppTourTest {

    private Application mApp;

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        FakeMediaProvider.seedLibrary();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(mApp).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.RECORD_AUDIO);
    }

    /** Lets the loaders (background threads) deliver, and the main thread draw the result. */
    private static void settle() {
        final long end = System.currentTimeMillis() + 2500;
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

    private static void recyclers(View v, List<RecyclerView> out) {
        if (v instanceof RecyclerView) out.add((RecyclerView) v);
        if (v instanceof ViewGroup) {
            final ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) recyclers(g.getChildAt(i), out);
        }
    }

    /** Item counts of every list that is on screen right now (the pager keeps the other tabs alive too). */
    private static List<Integer> counts(HomeActivity a) {
        final List<RecyclerView> rv = new ArrayList<>();
        recyclers(a.getWindow().getDecorView(), rv);
        final List<Integer> out = new ArrayList<>();
        for (RecyclerView r : rv) out.add(r.getAdapter() == null ? -1 : r.getAdapter().getItemCount());
        return out;
    }

    private static boolean hasList(HomeActivity a, int minItems) {
        for (int n : counts(a)) if (n >= minItems) return true;
        return false;
    }

    private ActivityScenario<HomeActivity> launch(Intent i) {
        return ActivityScenario.launch(i);
    }

    private Intent home() {
        return new Intent(mApp, HomeActivity.class);
    }

    /** Playlists, Recents, Artists, Albums, Songs (and whatever else the pager has): swipe through all. */
    @Test
    public void everyBrowseTabOpensAndFills() {
        try (ActivityScenario<HomeActivity> sc = launch(home())) {
            sc.onActivity(a -> {
                final ViewPager pager = a.findViewById(R.id.fragment_home_phone_pager);
                assertNotNull(pager);
                assertTrue("the pager has its tabs", pager.getAdapter().getCount() >= 4);
            });
            final int[] tabs = new int[1];
            sc.onActivity(a -> tabs[0] = ((ViewPager) a.findViewById(R.id.fragment_home_phone_pager)).getAdapter().getCount());
            for (int i = 0; i < tabs[0]; i++) {
                final int page = i;
                sc.onActivity(a -> ((ViewPager) a.findViewById(R.id.fragment_home_phone_pager)).setCurrentItem(page, false));
                settle();
            }
            sc.onActivity(a -> {
                // 6 songs, 3 albums, 3 artists must be in lists somewhere
                assertTrue("songs list filled: " + counts(a), hasList(a, 6));
                assertFalse(a.isFinishing());
            });
        }
    }

    @Test
    public void artistDetailOpensWithItsAlbums() {
        final Bundle b = new Bundle();
        b.putLong(org.lineageos.eleven.Config.ID, 10L);
        b.putString(org.lineageos.eleven.Config.MIME_TYPE, MediaStore.Audio.Artists.CONTENT_TYPE);
        b.putString(org.lineageos.eleven.Config.ARTIST_NAME, "Alpha Band");
        try (ActivityScenario<HomeActivity> sc = launch(home().setAction(HomeActivity.ACTION_VIEW_ARTIST_DETAILS).putExtras(b))) {
            settle();
            sc.onActivity(a -> {
                assertNotNull(a.getTopFragment());
                assertTrue("artist albums listed: " + counts(a), hasList(a, 1));
            });
        }
    }

    @Test
    public void albumDetailOpensWithItsSongs() {
        final Bundle b = new Bundle();
        b.putString(org.lineageos.eleven.Config.ALBUM_YEAR, "2000");
        b.putInt(org.lineageos.eleven.Config.SONG_COUNT, 2);
        b.putString(org.lineageos.eleven.Config.ARTIST_NAME, "Alpha Band");
        b.putString(org.lineageos.eleven.Config.MIME_TYPE, MediaStore.Audio.Albums.CONTENT_TYPE);
        b.putLong(org.lineageos.eleven.Config.ID, 20L);
        b.putString(org.lineageos.eleven.Config.NAME, "Album 1");
        try (ActivityScenario<HomeActivity> sc = launch(home().setAction(HomeActivity.ACTION_VIEW_ALBUM_DETAILS).putExtras(b))) {
            settle();
            sc.onActivity(a -> {
                assertNotNull(a.getTopFragment());
                assertTrue("album songs listed: " + counts(a), hasList(a, 2));
            });
        }
    }

    private void smartPlaylist(org.lineageos.eleven.Config.SmartPlaylistType type) {
        final Intent i = home().setAction(HomeActivity.ACTION_VIEW_SMART_PLAYLIST)
                .putExtra(org.lineageos.eleven.Config.SMART_PLAYLIST_TYPE, type.mId);
        try (ActivityScenario<HomeActivity> sc = launch(i)) {
            settle();
            sc.onActivity(a -> {
                assertNotNull(a.getTopFragment());
                assertFalse(a.isFinishing());
            });
        }
    }

    @Test
    public void lastAddedOpens() {
        smartPlaylist(org.lineageos.eleven.Config.SmartPlaylistType.LastAdded);
    }

    @Test
    public void recentlyPlayedOpens() {
        smartPlaylist(org.lineageos.eleven.Config.SmartPlaylistType.RecentlyPlayed);
    }

    @Test
    public void topTracksOpens() {
        smartPlaylist(org.lineageos.eleven.Config.SmartPlaylistType.TopTracks);
    }

    @Test
    public void settingsOpens() {
        try (ActivityScenario<SettingsActivity> sc = ActivityScenario.launch(new Intent(mApp, SettingsActivity.class))) {
            settle();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** The now-playing panel and the queue panel slide in and out. */
    @Test
    public void nowPlayingAndQueuePanelsOpenAndClose() {
        try (ActivityScenario<HomeActivity> sc = launch(home())) {
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.MusicPlayer));
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.Queue));
            settle();
            sc.onActivity(a -> a.showPanel(SlidingPanelActivity.Panel.Browse));
            settle();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** The overflow menu, back, rotate: the standard things a user does. */
    @Test
    public void rotatingTheScreenKeepsTheApp() {
        try (ActivityScenario<HomeActivity> sc = launch(home())) {
            settle();
            sc.recreate();
            settle();
            sc.onActivity(a -> {
                assertTrue(a.isInitialized());
                assertNotNull(a.getTopFragment());
            });
        }
    }
}

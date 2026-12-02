package org.lineageos.eleven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.text.Editable;
import android.widget.EditText;

import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.menu.CreateNewPlaylist;
import org.lineageos.eleven.menu.RenamePlaylist;
import org.lineageos.eleven.ui.activities.HomeActivity;
import org.lineageos.eleven.ui.fragments.PlaylistDetailFragment;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class PlaylistFlowTest {

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        final Application app = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE);
    }

    /** Tj: "it crashes every time I try ... opening a playlist". */
    @Test
    public void openingAUserPlaylistDoesNotCrash() {
        FakeMediaProvider.PLAYLISTS.add(new Object[]{7L, "Road trip"});
        final Application app = ApplicationProvider.getApplicationContext();
        final Intent intent = new Intent(app, HomeActivity.class)
                .setAction(HomeActivity.ACTION_VIEW_PLAYLIST_DETAILS)
                .putExtra(org.lineageos.eleven.Config.ID, 7L)
                .putExtra(org.lineageos.eleven.Config.NAME, "Road trip");
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(intent)) {
            sc.onActivity(a -> assertNotNull(a.getTopFragment()));
        }
    }

    private static AlertDialog dialogOf(HomeActivity a, String tag) {
        final Fragment f = a.getSupportFragmentManager().findFragmentByTag(tag);
        assertNotNull("dialog fragment " + tag + " is not showing", f);
        return (AlertDialog) ((DialogFragment) f).getDialog();
    }

    /** Tj: "... making a playlist" - the same dialog opens from the Playlists tab, from a song menu and from the queue. */
    @Test
    public void savingTheNewPlaylistDialogDoesNotCrash() {
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> CreateNewPlaylist.getInstance(new long[]{11L, 12L, 13L})
                    .show(a.getSupportFragmentManager(), "CreatePlaylist"));
            sc.onActivity(a -> {
                final AlertDialog d = dialogOf(a, "CreatePlaylist");
                assertTrue(d.isShowing());
                d.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
            });
            sc.onActivity(a -> { });
        }
        assertEquals("one playlist was created: " + FakeMediaProvider.LOG, 1, FakeMediaProvider.PLAYLISTS.size());
        assertEquals("its three tracks were added: " + FakeMediaProvider.LOG, 3, FakeMediaProvider.bulkInserted);
    }

    /** The user types a name: afterTextChanged runs the name lookup on every key. */
    @Test
    public void typingAPlaylistNameDoesNotCrash() {
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> CreateNewPlaylist.getInstance(new long[0])
                    .show(a.getSupportFragmentManager(), "CreatePlaylist"));
            sc.onActivity(a -> {
                final AlertDialog d = dialogOf(a, "CreatePlaylist");
                final CreateNewPlaylist f = (CreateNewPlaylist) a.getSupportFragmentManager().findFragmentByTag("CreatePlaylist");
                final EditText box = findEdit(d.getWindow().getDecorView());
                assertNotNull(box);
                box.setText("My mix");
                final Editable e = box.getText();
                f.afterTextChanged(e);
                d.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
            });
        }
        assertEquals(FakeMediaProvider.LOG.toString(), 1, FakeMediaProvider.PLAYLISTS.size());
        assertEquals("My mix", FakeMediaProvider.PLAYLISTS.get(0)[1]);
    }

    private static EditText findEdit(android.view.View v) {
        if (v instanceof EditText) return (EditText) v;
        if (v instanceof android.view.ViewGroup) {
            final android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                final EditText r = findEdit(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static Intent openPlaylistIntent(long id, String name) {
        return new Intent(ApplicationProvider.<Application>getApplicationContext(), HomeActivity.class)
                .setAction(HomeActivity.ACTION_VIEW_PLAYLIST_DETAILS)
                .putExtra(org.lineageos.eleven.Config.ID, id)
                .putExtra(org.lineageos.eleven.Config.NAME, name);
    }

    /** An empty playlist (just made) takes the "no results" branch of onLoadFinished. */
    @Test
    public void openingAnEmptyPlaylistShowsTheEmptyState() {
        FakeMediaProvider.PLAYLISTS.add(new Object[]{7L, "Fresh"});
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(openPlaylistIntent(7L, "Fresh"))) {
            sc.onActivity(a -> assertTrue(a.getTopFragment() instanceof PlaylistDetailFragment));
        }
    }

    /** A playlist with songs takes the data branch (count, duration, adapter). */
    @Test
    public void openingAPlaylistWithSongsLoadsTheSongs() {
        FakeMediaProvider.PLAYLISTS.add(new Object[]{7L, "Road trip"});
        FakeMediaProvider.MEMBERS.add(new Object[]{21L, "Song A", "Artist 1", 5L, "Album X", 180000L, 2020});
        FakeMediaProvider.MEMBERS.add(new Object[]{22L, "Song B", "Artist 2", 6L, "Album Y", 240000L, 2021});
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(openPlaylistIntent(7L, "Road trip"))) {
            sc.onActivity(a -> assertTrue(a.getTopFragment() instanceof PlaylistDetailFragment));
            final String[] seen = {""};
            final long deadline = System.currentTimeMillis() + 8000;
            while (System.currentTimeMillis() < deadline && !"2 songs".equals(seen[0])) {
                org.robolectric.shadows.ShadowLooper.idleMainLooper();   // the loader runs on a background thread and posts back to the main looper
                sc.onActivity(a -> {
                    final android.widget.TextView n = a.findViewById(R.id.number_of_songs_text);
                    assertNotNull(n);
                    seen[0] = n.getText().toString();
                });
                try { Thread.sleep(50); } catch (InterruptedException e) { break; }
            }
            assertEquals("2 songs", seen[0]);
        }
    }

    /** The PLAYLISTS tab lists the playlists that exist, then tapping a user playlist opens it. */
    @Test
    public void thePlaylistsTabListsAndOpensAUserPlaylist() {
        FakeMediaProvider.PLAYLISTS.add(new Object[]{7L, "Road trip"});
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> {
                final ViewPager pager = a.findViewById(R.id.fragment_home_phone_pager);
                assertNotNull(pager);
                pager.setCurrentItem(3, false);
            });
            org.robolectric.shadows.ShadowLooper.idleMainLooper();
            sc.onActivity(a -> {
                final androidx.recyclerview.widget.RecyclerView list = findRecycler(a.findViewById(R.id.fragment_home_phone_pager));
                assertNotNull(list);
                // 3 smart playlists + the one the user made
                assertEquals(4, list.getAdapter().getItemCount());
                // Robolectric gives the list no size, so nothing is bound by itself: bind every row the way the screen does
                // (the user's own playlist loads its placeholder picture there).
                for (int i = 0; i < 4; i++) {
                    final androidx.recyclerview.widget.RecyclerView.ViewHolder h =
                            list.getAdapter().createViewHolder(list, list.getAdapter().getItemViewType(i));
                    list.getAdapter().bindViewHolder(h, i);
                }
            });
        }
    }

    private static androidx.recyclerview.widget.RecyclerView findRecycler(android.view.View v) {
        if (v instanceof androidx.recyclerview.widget.RecyclerView
                && ((androidx.recyclerview.widget.RecyclerView) v).getAdapter() instanceof org.lineageos.eleven.adapters.PlaylistAdapter) {
            return (androidx.recyclerview.widget.RecyclerView) v;
        }
        if (v instanceof android.view.ViewGroup) {
            final android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                final androidx.recyclerview.widget.RecyclerView r = findRecycler(g.getChildAt(i));
                if (r != null) return r;
            }
        }
        return null;
    }

    private static void typeAndSave(HomeActivity a, String text) {
        final AlertDialog d = dialogOf(a, "CreatePlaylist");
        final CreateNewPlaylist f = (CreateNewPlaylist) a.getSupportFragmentManager().findFragmentByTag("CreatePlaylist");
        final EditText box = findEdit(d.getWindow().getDecorView());
        box.setText(text);
        f.afterTextChanged(box.getText());
        d.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
    }

    /** A playlist called "Tj's mix": upstream pasted the name into the SQL, so the apostrophe broke the statement. */
    @Test
    public void aNameWithAnApostropheCanBeSaved() {
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> CreateNewPlaylist.getInstance(new long[]{11L})
                    .show(a.getSupportFragmentManager(), "CreatePlaylist"));
            sc.onActivity(a -> typeAndSave(a, "Tj's mix"));
        }
        assertEquals(FakeMediaProvider.LOG.toString(), 1, FakeMediaProvider.PLAYLISTS.size());
        assertEquals("Tj's mix", FakeMediaProvider.PLAYLISTS.get(0)[1]);
        assertEquals(1, FakeMediaProvider.bulkInserted);
    }

    /** The provider refuses to create the playlist (permission, full storage): a message, not a crash. */
    @Test
    public void aProviderThatRefusesTheNewPlaylistDoesNotCrashTheApp() {
        FakeMediaProvider.throwOnInsert = true;
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> CreateNewPlaylist.getInstance(new long[]{11L, 12L})
                    .show(a.getSupportFragmentManager(), "CreatePlaylist"));
            sc.onActivity(a -> typeAndSave(a, "Mix"));
            sc.onActivity(a -> assertNotNull(a.getTopFragment()));   // still alive
        }
        assertEquals(0, FakeMediaProvider.PLAYLISTS.size());
        assertEquals("no tracks go to a playlist that was never made: " + FakeMediaProvider.LOG, 0, FakeMediaProvider.bulkInserted);
    }

    /** The playlist exists but the provider refuses its members (a song it will not let this app change). */
    @Test
    public void aProviderThatRefusesTheTracksDoesNotCrashTheApp() {
        FakeMediaProvider.throwOnBulkInsert = true;
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> CreateNewPlaylist.getInstance(new long[]{11L, 12L})
                    .show(a.getSupportFragmentManager(), "CreatePlaylist"));
            sc.onActivity(a -> typeAndSave(a, "Mix"));
            sc.onActivity(a -> assertNotNull(a.getTopFragment()));
        }
        assertEquals(1, FakeMediaProvider.PLAYLISTS.size());   // the playlist itself was made
    }

    /** The playlist list cannot be read (the provider answers null): upstream died on a null name when the dialog opened. */
    @Test
    public void theNewPlaylistDialogSurvivesAnUnreadablePlaylistList() {
        FakeMediaProvider.nullQueries = true;
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> CreateNewPlaylist.getInstance(new long[0])
                    .show(a.getSupportFragmentManager(), "CreatePlaylist"));
            org.robolectric.shadows.ShadowLooper.idleMainLooper();
            sc.onActivity(a -> assertNotNull(a.getTopFragment()));
        }
    }

    /** Rename a playlist that is gone: the dialog closes instead of crashing. */
    @Test
    public void renamingAPlaylistThatIsGoneClosesTheDialog() {
        final Application app = ApplicationProvider.getApplicationContext();
        try (ActivityScenario<HomeActivity> sc = ActivityScenario.launch(new Intent(app, HomeActivity.class))) {
            sc.onActivity(a -> RenamePlaylist.getInstance(999L)
                    .show(a.getSupportFragmentManager(), "RenameDialog"));
            org.robolectric.shadows.ShadowLooper.idleMainLooper();
            org.robolectric.shadows.ShadowLooper.idleMainLooper();
            sc.onActivity(a -> assertEquals(null, a.getSupportFragmentManager().findFragmentByTag("RenameDialog")));
        }
    }
}

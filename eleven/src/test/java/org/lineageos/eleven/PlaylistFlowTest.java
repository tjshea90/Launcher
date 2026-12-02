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

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.menu.CreateNewPlaylist;
import org.lineageos.eleven.ui.activities.HomeActivity;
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
}

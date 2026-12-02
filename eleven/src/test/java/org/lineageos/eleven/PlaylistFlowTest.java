package org.lineageos.eleven;

import static org.junit.Assert.assertNotNull;

import android.Manifest;
import android.app.Application;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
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
}

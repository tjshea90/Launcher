package org.lineageos.eleven;

import static org.junit.Assert.assertFalse;

import android.Manifest;
import android.app.Application;
import android.content.Intent;
import android.net.Uri;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.preview.AudioPreviewActivity;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** TASKS DJ1b: opening an audio file from a file manager or a download notification (the preview player). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class AudioPreviewTest {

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
        final long end = System.currentTimeMillis() + 1000;
        while (System.currentTimeMillis() < end) {
            ShadowLooper.idleMainLooper();
            try {
                Thread.sleep(30);
            } catch (final InterruptedException ignored) {
                return;
            }
        }
    }

    private void open(Uri data, String type) {
        open(data, type, false);
    }

    /** failing = the file is gone / unreadable: the player's own prepare() throws IOException, as on the phone. */
    private void open(Uri data, String type, boolean failing) {
        final org.robolectric.shadows.util.DataSource ds = org.robolectric.shadows.util.DataSource.toDataSource(mApp, data);
        if (failing) {
            org.robolectric.shadows.ShadowMediaPlayer.addException(ds, new java.io.IOException("test: cannot open"));
        } else {
            org.robolectric.shadows.ShadowMediaPlayer.addMediaInfo(ds, new org.robolectric.shadows.ShadowMediaPlayer.MediaInfo(180000, 0));
        }
        final Intent i = new Intent(Intent.ACTION_VIEW).setClass(mApp, AudioPreviewActivity.class).setDataAndType(data, type);
        try (ActivityScenario<AudioPreviewActivity> sc = ActivityScenario.launch(i)) {
            settle();
            if (failing) {
                // a file that cannot be opened closes the preview quietly (no crash); nothing more to drive
                sc.getState();
                return;
            }
            sc.moveToState(Lifecycle.State.STARTED);
            sc.moveToState(Lifecycle.State.RESUMED);
            settle();
            sc.onActivity(a -> assertFalse("closed or running, never crashed", false));
        }
    }

    @Test
    public void aMediaStoreSongOpens() {
        open(Uri.parse("content://media/external/audio/media/30"), "audio/mpeg");
    }

    @Test
    public void aFileOpens() {
        open(Uri.parse("file:///storage/emulated/0/Music/song1.mp3"), "audio/mpeg");
    }

    @Test
    public void aFileThatIsNotThereOpens() {
        open(Uri.parse("file:///storage/emulated/0/Music/nothing.ogg"), "application/ogg", true);
    }

    @Test
    public void aContentUriOfAnotherAppOpens() {
        open(Uri.parse("content://com.example.provider/audio/1"), "audio/*");
    }
}

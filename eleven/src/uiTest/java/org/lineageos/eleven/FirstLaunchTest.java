package org.lineageos.eleven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Intent;
import android.content.pm.PackageManager;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.HomeActivity;
import org.lineageos.eleven.ui.fragments.phone.MusicBrowserPhoneFragment;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

/**
 * Tj, 2026-12-02: "After I first installed the last version, the first time I opened it, the app
 * crashed. But it works after the first crash."
 *
 * The first start of a new install has no storage permission. HomeActivity then asks for it and
 * skips init() (no layout yet) until the answer comes. These tests run exactly that: NO storage
 * permission is granted in setUp (the playlist tests grant it, so they never saw this path).
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class FirstLaunchTest {

    private static final String[] STORAGE = {
            Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};

    private Application mApp;

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
        // deliberately NOT granting any storage permission: this is a fresh install
        assertEquals(PackageManager.PERMISSION_DENIED,
                mApp.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE));
    }

    private ActivityScenario<HomeActivity> launch() {
        return ActivityScenario.launch(new Intent(mApp, HomeActivity.class));
    }

    /** The crash itself: create, start, resume with the permission question still open. */
    @Test
    public void firstStartWhileAskingForStoragePermissionDoesNotCrash() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            assertEquals(Lifecycle.State.RESUMED, sc.getState());
            sc.onActivity(a -> {
                assertFalse("still waiting for the answer, not finished", a.isFinishing());
                assertFalse("no screen yet: init() waits for the permission", a.isInitialized());
                assertNull("nothing to show yet", a.getTopFragment());
            });
        }
    }

    /** Window focus, pause/resume and stop/start while the permission dialog is on screen. */
    @Test
    public void lifecycleWhileTheDialogIsUpDoesNotCrash() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            sc.onActivity(a -> a.onWindowFocusChanged(true));
            sc.onActivity(a -> a.onWindowFocusChanged(false));
            sc.moveToState(Lifecycle.State.STARTED);   // the permission dialog covers it
            sc.moveToState(Lifecycle.State.RESUMED);
            sc.moveToState(Lifecycle.State.CREATED);   // stopped
            sc.moveToState(Lifecycle.State.RESUMED);   // back again
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** A playback broadcast must not reach views that do not exist yet. */
    @Test
    public void playbackBroadcastBeforeTheScreenExistsDoesNotCrash() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            for (final String action : new String[]{
                    MusicPlaybackService.META_CHANGED, MusicPlaybackService.PLAYSTATE_CHANGED,
                    MusicPlaybackService.REFRESH, MusicPlaybackService.PLAYLIST_CHANGED}) {
                mApp.sendBroadcast(new Intent(action));
            }
            org.robolectric.shadows.ShadowLooper.idleMainLooper();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** Back pressed while nothing is built yet (the dialog can lose focus). */
    @Test
    public void backBeforeTheScreenExistsDoesNotCrash() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            sc.onActivity(a -> a.getOnBackPressedDispatcher().onBackPressed());
        }
    }

    /** The user taps Allow: the app must build its screen and show the music list. */
    @Test
    public void grantingThePermissionBuildsTheScreen() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            sc.onActivity(a -> {
                Shadows.shadowOf(mApp).grantPermissions(STORAGE);
                a.onRequestPermissionsResult(
                        org.lineageos.eleven.utils.PreferenceUtils.PERMISSION_REQUEST_STORAGE,
                        STORAGE, new int[]{PackageManager.PERMISSION_GRANTED,
                                PackageManager.PERMISSION_GRANTED});
            });
            sc.moveToState(Lifecycle.State.STARTED);
            sc.moveToState(Lifecycle.State.RESUMED);
            sc.onActivity(a -> {
                assertTrue("screen is built after the grant", a.isInitialized());
                assertNotNull(a.getTopFragment());
                assertTrue(a.getTopFragment() instanceof MusicBrowserPhoneFragment);
                assertNotNull(a.findViewById(R.id.sliding_layout));
                assertFalse(a.isFinishing());
            });
        }
    }

    /** The permission dialog is interrupted (screen rotated): the answer is EMPTY, not "granted". */
    @Test
    public void anInterruptedPermissionRequestDoesNotBuildTheScreen() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            sc.onActivity(a -> a.onRequestPermissionsResult(
                    org.lineageos.eleven.utils.PreferenceUtils.PERMISSION_REQUEST_STORAGE,
                    new String[0], new int[0]));
            sc.onActivity(a -> {
                assertFalse("not finished: the next instance asks again", a.isFinishing());
                assertFalse("no screen built without the permission", a.isInitialized());
            });
        }
    }

    /** The user taps Deny: the app closes, no crash. */
    @Test
    public void denyingThePermissionClosesTheAppWithoutCrash() {
        try (ActivityScenario<HomeActivity> sc = launch()) {
            sc.onActivity(a -> a.onRequestPermissionsResult(
                    org.lineageos.eleven.utils.PreferenceUtils.PERMISSION_REQUEST_STORAGE,
                    STORAGE, new int[]{PackageManager.PERMISSION_DENIED,
                            PackageManager.PERMISSION_DENIED}));
            sc.onActivity(a -> assertTrue(a.isFinishing()));
        }
    }

    /** Second start (permission now granted) still builds the screen straight away. */
    @Test
    public void startWithPermissionAlreadyGrantedBuildsTheScreen() {
        Shadows.shadowOf(mApp).grantPermissions(STORAGE);
        try (ActivityScenario<HomeActivity> sc = launch()) {
            sc.onActivity(a -> {
                assertTrue(a.isInitialized());
                assertTrue(a.getTopFragment() instanceof MusicBrowserPhoneFragment);
            });
        }
    }
}

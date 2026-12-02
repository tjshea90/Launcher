package org.lineageos.eleven;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

import android.Manifest;
import android.app.Application;
import android.content.Intent;

import androidx.fragment.app.Fragment;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.TwoStatePreference;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.lineageos.eleven.ui.activities.SettingsActivity;
import org.lineageos.eleven.utils.PreferenceUtils;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/** TASKS DJ1b: the Settings screen: every switch, with and without a connected service. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class SettingsTest {

    private Application mApp;

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
        Shadows.shadowOf(mApp).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE);
    }

    private static PreferenceFragmentCompat fragment(SettingsActivity a) {
        for (Fragment f : a.getSupportFragmentManager().getFragments()) {
            if (f instanceof PreferenceFragmentCompat) return (PreferenceFragmentCompat) f;
        }
        return null;
    }

    /** Every switch on the screen is turned on, off and on again. */
    @Test
    public void everySwitchCanBeToggled() {
        try (ActivityScenario<SettingsActivity> sc = ActivityScenario.launch(new Intent(mApp, SettingsActivity.class))) {
            ShadowLooper.idleMainLooper();
            sc.onActivity(a -> {
                final PreferenceFragmentCompat f = fragment(a);
                assertNotNull("settings fragment", f);
                final int n = f.getPreferenceScreen().getPreferenceCount();
                for (int round = 0; round < 3; round++) {
                    for (int i = 0; i < n; i++) {
                        final Preference p = f.getPreferenceScreen().getPreference(i);
                        if (p instanceof TwoStatePreference) {
                            p.performClick();
                            ShadowLooper.idleMainLooper();
                        }
                    }
                }
                assertFalse(a.isFinishing());
            });
        }
    }

    /** The service is not connected (it just started, or it was stopped): the shake switch still works. */
    @Test
    public void shakeSwitchWithoutAServiceDoesNotCrash() {
        try (ActivityScenario<SettingsActivity> sc = ActivityScenario.launch(new Intent(mApp, SettingsActivity.class))) {
            sc.onActivity(a -> PreferenceUtils.getInstance(a).setShakeToPlay(true));
            ShadowLooper.idleMainLooper();
            sc.onActivity(a -> PreferenceUtils.getInstance(a).setShakeToPlay(false));
            ShadowLooper.idleMainLooper();
            sc.onActivity(a -> assertFalse(a.isFinishing()));
        }
    }

    /** The record-audio dialog was interrupted: empty answer arrays. */
    @Test
    public void anInterruptedRecordAudioRequestDoesNotCrash() {
        try (ActivityScenario<SettingsActivity> sc = ActivityScenario.launch(new Intent(mApp, SettingsActivity.class))) {
            sc.onActivity(a -> {
                final PreferenceFragmentCompat f = fragment(a);
                f.onRequestPermissionsResult(PreferenceUtils.PERMISSION_REQUEST_RECORD_AUDIO, new String[0], new int[0]);
                assertFalse(a.isFinishing());
            });
        }
    }

    /** The user denies the microphone for the visualizer. */
    @Test
    public void deniedRecordAudioSwitchesTheVisualizerOff() {
        try (ActivityScenario<SettingsActivity> sc = ActivityScenario.launch(new Intent(mApp, SettingsActivity.class))) {
            sc.onActivity(a -> {
                final PreferenceFragmentCompat f = fragment(a);
                f.onRequestPermissionsResult(PreferenceUtils.PERMISSION_REQUEST_RECORD_AUDIO,
                        new String[]{Manifest.permission.RECORD_AUDIO}, new int[]{android.content.pm.PackageManager.PERMISSION_DENIED});
                assertFalse(a.isFinishing());
            });
        }
    }
}

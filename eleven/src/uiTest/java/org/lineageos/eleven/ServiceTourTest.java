package org.lineageos.eleven;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.app.Application;
import android.content.Intent;
import android.os.IBinder;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ServiceController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLooper;

/**
 * TASKS DJ1b: the playback service, driven through its AIDL interface the way the screens, the
 * widgets and the headset buttons do. There is no real audio here (Robolectric's MediaPlayer
 * fake), so what is checked is: no exception, the queue bookkeeping is right.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 29)
public class ServiceTourTest {

    private Application mApp;

    @Before
    public void setUp() {
        FakeMediaProvider.reset();
        FakeMediaProvider.seedLibrary();
        Robolectric.setupContentProvider(FakeMediaProvider.class, "media");
        mApp = ApplicationProvider.getApplicationContext();
    }

    private void grant() {
        Shadows.shadowOf(mApp).grantPermissions(Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE);
    }

    private static void idle() {
        ShadowLooper.idleMainLooper();
    }

    /** Everything the screens do, in a plausible order. */
    @Test
    public void theQueueAndTheTransportControlsWork() throws Exception {
        grant();
        final ServiceController<MusicPlaybackService> c = Robolectric.buildService(MusicPlaybackService.class);
        final MusicPlaybackService svc = c.create().get();
        final IElevenService s = IElevenService.Stub.asInterface(svc.onBind(new Intent(mApp, MusicPlaybackService.class)));
        assertNotNull(s);

        s.open(new long[]{30, 31, 32, 33, 34, 35}, 0, -1, org.lineageos.eleven.Config.IdType.NA.mId);
        idle();
        assertEquals(6, s.getQueueSize());
        assertEquals(0, s.getQueuePosition());
        assertEquals(30L, s.getQueueItemAtPosition(0));

        s.play(); idle();
        s.pause(); idle();
        s.next(); idle();
        s.next(); idle();
        s.prev(false); idle();
        s.prev(true); idle();
        s.setQueuePosition(3); idle();
        assertEquals(3, s.getQueuePosition());
        s.seek(1000); s.seekRelative(500); s.seekRelative(-100000);
        s.duration(); s.position(); s.isPlaying(); s.getAudioId(); s.getArtistName(); s.getAlbumName();
        s.getTrackName(); s.getPath(); s.getAlbumId(); s.getArtistId(); s.getNextAudioId(); s.getPreviousAudioId();
        s.getCurrentTrack(); s.getTrack(0); s.getAudioSessionId(); s.getMediaMountedCount();

        s.setShuffleMode(MusicPlaybackService.SHUFFLE_NORMAL); idle();
        s.next(); idle();
        s.prev(false); idle();
        s.getQueueHistorySize(); s.getQueueHistoryList(); s.getQueueHistoryPosition(0);
        s.setShuffleMode(MusicPlaybackService.SHUFFLE_NONE);
        for (int mode : new int[]{MusicPlaybackService.REPEAT_ALL, MusicPlaybackService.REPEAT_CURRENT, MusicPlaybackService.REPEAT_NONE}) {
            s.setRepeatMode(mode);
            assertEquals(mode, s.getRepeatMode());
        }

        s.enqueue(new long[]{31}, MusicPlaybackService.NEXT, -1, org.lineageos.eleven.Config.IdType.NA.mId); idle();
        s.enqueue(new long[]{32}, MusicPlaybackService.LAST, -1, org.lineageos.eleven.Config.IdType.NA.mId); idle();
        assertEquals(8, s.getQueueSize());
        s.moveQueueItem(0, 3); idle();
        s.moveQueueItem(3, 0); idle();
        assertEquals(1, s.removeTracks(1, 1)); idle();
        s.removeTrack(31L); idle();
        s.removeTrackAtPosition(34L, 3); idle();
        s.refresh(); s.playlistChanged();
        s.setShakeToPlayEnabled(true); s.setShakeToPlayEnabled(false);
        s.stop(); idle();

        // a clean unbind and shutdown saves the queue
        svc.onUnbind(new Intent());
        c.destroy();
    }

    /** An empty queue and out-of-range positions must be harmless. */
    @Test
    public void emptyAndOutOfRangeAreHarmless() throws Exception {
        grant();
        final MusicPlaybackService svc = Robolectric.buildService(MusicPlaybackService.class).create().get();
        final IElevenService s = IElevenService.Stub.asInterface(svc.onBind(new Intent()));
        s.play(); s.pause(); s.next(); s.prev(false); s.stop();
        s.setQueuePosition(99); s.setQueuePosition(-1);
        s.moveQueueItem(5, 9);
        s.removeTracks(3, 1); s.removeTracks(-1, 50);
        s.open(new long[0], 0, -1, 0);
        s.open(new long[]{30, 31}, 7, -1, 0);   // position beyond the list
        s.enqueue(new long[0], MusicPlaybackService.LAST, -1, 0);
        idle();
        assertTrue(s.getQueueSize() >= 0);
        s.getTrack(500);
        s.getQueueItemAtPosition(500);
        s.getQueueHistoryPosition(500);
    }

    /** The headset buttons, notification buttons and widgets all arrive as commands. */
    @Test
    public void everyCommandIntentIsHandled() throws Exception {
        grant();
        final ServiceController<MusicPlaybackService> c = Robolectric.buildService(MusicPlaybackService.class);
        final MusicPlaybackService svc = c.create().get();
        final IElevenService s = IElevenService.Stub.asInterface(svc.onBind(new Intent()));
        s.open(new long[]{30, 31, 32}, 0, -1, 0);
        int id = 1;
        for (final String cmd : new String[]{MusicPlaybackService.CMDPLAY, MusicPlaybackService.CMDPAUSE,
                MusicPlaybackService.CMDTOGGLEPAUSE, MusicPlaybackService.CMDNEXT, MusicPlaybackService.CMDPREVIOUS,
                MusicPlaybackService.CMDHEADSETHOOK, MusicPlaybackService.CMDSTOP}) {
            svc.onStartCommand(new Intent(MusicPlaybackService.SERVICECMD)
                    .putExtra(MusicPlaybackService.CMDNAME, cmd), 0, id++);
            idle();
        }
        for (final String act : new String[]{MusicPlaybackService.TOGGLEPAUSE_ACTION, MusicPlaybackService.PAUSE_ACTION,
                MusicPlaybackService.NEXT_ACTION, MusicPlaybackService.PREVIOUS_ACTION,
                MusicPlaybackService.PREVIOUS_FORCE_ACTION, MusicPlaybackService.REPEAT_ACTION,
                MusicPlaybackService.SHUFFLE_ACTION, MusicPlaybackService.STOP_ACTION}) {
            svc.onStartCommand(new Intent(act), 0, id++);
            idle();
        }
        svc.onStartCommand(null, 0, id++);   // the system restarts a sticky service with a null intent
        c.destroy();
    }

    /**
     * Fresh install: the storage permission is not granted yet but a widget, the headset or the
     * system starts the service. It must stop itself quietly and survive every call.
     */
    @Test
    public void withoutStoragePermissionTheServiceStaysQuiet() throws Exception {
        final ServiceController<MusicPlaybackService> c = Robolectric.buildService(MusicPlaybackService.class);
        final MusicPlaybackService svc = c.create().get();
        final IBinder b = svc.onBind(new Intent());
        final IElevenService s = IElevenService.Stub.asInterface(b);
        // the screens call these while nothing is playing
        s.isPlaying(); s.getQueueSize(); s.getAudioId(); s.getTrackName(); s.getArtistName(); s.getAlbumName();
        s.getQueue(); s.getShuffleMode(); s.getRepeatMode(); s.getAudioSessionId(); s.duration(); s.position();
        s.getCurrentTrack(); s.getQueuePosition(); s.getMediaMountedCount(); s.getQueueHistorySize();
        s.play(); s.pause(); s.next(); s.prev(false); s.stop(); s.refresh(); s.playlistChanged();
        s.open(new long[]{30}, 0, -1, 0);
        s.setShuffleMode(1); s.setRepeatMode(1); s.setShakeToPlayEnabled(true);
        svc.onStartCommand(new Intent(MusicPlaybackService.SERVICECMD)
                .putExtra(MusicPlaybackService.CMDNAME, MusicPlaybackService.CMDTOGGLEPAUSE), 0, 1);
        svc.onStartCommand(null, 0, 2);
        svc.onUnbind(new Intent());
        svc.onRebind(new Intent());
        c.destroy();
    }
}

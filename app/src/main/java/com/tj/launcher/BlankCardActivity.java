package com.tj.launcher;

import android.app.Activity;
import android.os.Bundle;

/** SO1: a blank card for {@link RecentsPush}. It is never launched: Android only makes its record and its place in the Recents list, and it is taken away half a second later. Should Android launch it after all, it goes at once. */
public class BlankCardActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        android.util.Log.w("TjPush", "a blank card was launched (it should not be): " + getIntent().getData());
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
    }
}

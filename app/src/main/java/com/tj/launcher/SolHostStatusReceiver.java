package com.tj.launcher;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** HS11: one status line from the Solitaire helper (only an app signed with our key can send it: the manifest guards it with the signature permission) for Launcher control. */
public class SolHostStatusReceiver extends BroadcastReceiver {
    /** Pure: the line as shown (one line, at most 160 characters), or null for nothing. */
    static String clean(String line) {
        if (line == null) return null;
        String s = line.replace('\n', ' ').replace('\r', ' ').trim();
        if (s.isEmpty()) return null;
        return s.length() > 160 ? s.substring(0, 160) : s;
    }

    @Override
    public void onReceive(Context c, Intent intent) {
        try {
            if (intent == null || !SolHost.HELPER_STATUS.equals(intent.getAction())) return;
            String s = clean(intent.getStringExtra("line"));
            if (s != null) SolHost.status(c, s);
        } catch (Throwable ignored) { }
    }
}

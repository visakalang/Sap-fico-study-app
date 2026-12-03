package com.ficoacademy.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Restores reminders after a restart, app update or clock change. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Reminders.scheduleAll(c);
    }
}

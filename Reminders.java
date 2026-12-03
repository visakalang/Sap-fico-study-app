package com.ficoacademy.app;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import java.util.Calendar;

/** Schedules one alarm per reminder and books the next one after each alarm fires. */
public class Reminders extends BroadcastReceiver {
    static final String CHANNEL = "study";

    @Override
    public void onReceive(Context c, Intent i) {
        int id = i.getIntExtra("id", 0);
        if (id == 1) notify(c, 1, "Morning study", "Time for 1 hour of SAP FICO learning.");
        if (id == 2) notify(c, 2, "Night revision", "Time for 1 hour of revision and practice.");
        if (id == 3) notify(c, 3, "Weekly progress", MainActivity.prefs(c).getString("summary", "Open the app to see your progress."));
        scheduleAll(c);
    }

    static void createChannel(Context c) {
        c.getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel(CHANNEL, "Study reminders", NotificationManager.IMPORTANCE_HIGH));
    }

    static void notify(Context c, int id, String title, String text) {
        createChannel(c);
        PendingIntent open = PendingIntent.getActivity(c, 0, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        c.getSystemService(NotificationManager.class).notify(id, new Notification.Builder(c, CHANNEL)
                .setSmallIcon(R.drawable.ic_stat).setContentTitle(title).setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setContentIntent(open).setAutoCancel(true).build());
    }

    static void scheduleAll(Context c) {
        SharedPreferences p = MainActivity.prefs(c);
        boolean on = p.getBoolean("on", false);
        set(c, 1, on, p.getString("m", "07:00"), false);
        set(c, 2, on, p.getString("n", "21:00"), false);
        set(c, 3, p.getBoolean("week", false), "10:00", true);
    }

    private static void set(Context c, int id, boolean enabled, String time, boolean sunday) {
        AlarmManager am = c.getSystemService(AlarmManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(c, id, new Intent(c, Reminders.class).putExtra("id", id),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        am.cancel(pi);
        if (!enabled) return;
        String[] t = time.split(":");
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, Integer.parseInt(t[0]));
        next.set(Calendar.MINUTE, Integer.parseInt(t[1]));
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        while (next.getTimeInMillis() <= System.currentTimeMillis() + 1000
                || (sunday && next.get(Calendar.DAY_OF_WEEK) != Calendar.SUNDAY)) {
            next.add(Calendar.DAY_OF_MONTH, 1);
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(), pi);
    }
}

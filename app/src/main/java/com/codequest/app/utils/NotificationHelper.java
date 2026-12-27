package com.codequest.app.utils;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.codequest.app.R;
import com.codequest.app.ui.MainActivity;

public final class NotificationHelper {
    private NotificationHelper() {}

    public static final String CHANNEL_ID = "daily_reminder";

    public static void createChannel(Context c) {
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Daily learning reminders",
                NotificationManager.IMPORTANCE_DEFAULT);
        ch.setDescription("Reminds you to complete a lesson and keep your streak alive.");
        NotificationManager nm = c.getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(ch);
    }

    public static boolean canNotify(Context c) {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return NotificationManagerCompat.from(c).areNotificationsEnabled();
    }

    public static void showReminder(Context c) {
        if (!canNotify(c)) return;
        Intent i = new Intent(c, MainActivity.class)
                .putExtra(MainActivity.EXTRA_OPEN_LEARN, true)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        Notification n = new NotificationCompat.Builder(c, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("CodeQuest")
                .setContentText(c.getString(R.string.reminder_text))
                .setStyle(new NotificationCompat.BigTextStyle().bigText(c.getString(R.string.reminder_text)))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        try {
            NotificationManagerCompat.from(c).notify(1001, n);
        } catch (SecurityException ignored) {
            // Permission revoked between the check and the call.
        }
    }
}

package com.codequest.app.notifications;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

public final class ReminderScheduler {
    private ReminderScheduler() {}

    private static final String WORK_NAME = "daily_reminder";

    /** Schedules a 24-hour periodic reminder whose first run is the next occurrence of hour:minute. */
    public static void schedule(Context c, int hour, int minute) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime first = now.toLocalDate().atTime(hour, minute);
        if (!first.isAfter(now)) first = first.plusDays(1);
        long delayMs = Duration.between(now, first).toMillis();
        PeriodicWorkRequest req = new PeriodicWorkRequest.Builder(ReminderWorker.class, 24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build();
        WorkManager.getInstance(c).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, req);
    }

    public static void cancel(Context c) {
        WorkManager.getInstance(c).cancelUniqueWork(WORK_NAME);
    }
}

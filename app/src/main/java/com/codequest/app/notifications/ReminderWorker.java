package com.codequest.app.notifications;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.codequest.app.data.database.AppDatabase;
import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.utils.DateHelper;
import com.codequest.app.utils.NotificationHelper;
import com.codequest.app.utils.Prefs;

public class ReminderWorker extends Worker {
    public ReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context c = getApplicationContext();
        if (!Prefs.reminderEnabled(c)) return Result.success();
        ActivityEntity today = AppDatabase.get(c).userDao().activityNow(DateHelper.today());
        if (today != null && today.xp > 0) return Result.success(); // already learned today
        NotificationHelper.showReminder(c);
        return Result.success();
    }
}

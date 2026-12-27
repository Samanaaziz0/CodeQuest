package com.codequest.app;

import android.app.Application;

import com.codequest.app.data.repository.AppRepository;
import com.codequest.app.utils.NotificationHelper;
import com.codequest.app.utils.Prefs;
import com.google.android.material.color.DynamicColors;

public class CodeQuestApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.applyTheme(this);
        if (Prefs.dynamicColors(this)) DynamicColors.applyToActivitiesIfAvailable(this);
        NotificationHelper.createChannel(this);
        AppRepository.get(this).ensureSeeded();
    }
}

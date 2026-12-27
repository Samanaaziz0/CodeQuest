package com.codequest.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public final class Prefs {
    private Prefs() {}

    public static final int THEME_SYSTEM = 0, THEME_LIGHT = 1, THEME_DARK = 2;

    private static SharedPreferences p(Context c) {
        return c.getSharedPreferences("codequest_prefs", Context.MODE_PRIVATE);
    }

    public static int themeMode(Context c) { return p(c).getInt("theme", THEME_SYSTEM); }
    public static void setThemeMode(Context c, int m) { p(c).edit().putInt("theme", m).apply(); applyTheme(c); }

    public static void applyTheme(Context c) {
        switch (themeMode(c)) {
            case THEME_LIGHT: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO); break;
            case THEME_DARK: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES); break;
            default: AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        }
    }

    public static boolean remember(Context c) { return p(c).getBoolean("remember", true); }
    public static void setRemember(Context c, boolean v) { p(c).edit().putBoolean("remember", v).apply(); }

    public static boolean isGuest(Context c) { return p(c).getBoolean("guest", false); }
    public static void setGuest(Context c, boolean v) { p(c).edit().putBoolean("guest", v).apply(); }

    public static boolean reminderEnabled(Context c) { return p(c).getBoolean("reminder", false); }
    public static void setReminderEnabled(Context c, boolean v) { p(c).edit().putBoolean("reminder", v).apply(); }
    public static int reminderHour(Context c) { return p(c).getInt("reminder_h", 19); }
    public static int reminderMinute(Context c) { return p(c).getInt("reminder_m", 0); }
    public static void setReminderTime(Context c, int h, int m) {
        p(c).edit().putInt("reminder_h", h).putInt("reminder_m", m).apply();
    }

    public static boolean dynamicColors(Context c) { return p(c).getBoolean("dynamic", false); }
    public static void setDynamicColors(Context c, boolean v) { p(c).edit().putBoolean("dynamic", v).apply(); }
}

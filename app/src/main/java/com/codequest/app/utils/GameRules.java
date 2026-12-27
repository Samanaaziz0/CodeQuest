package com.codequest.app.utils;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Pure game logic (no Android dependencies) so it can be unit tested. */
public final class GameRules {
    private GameRules() {}

    public static final int XP_LESSON = 20;
    public static final int XP_QUIZ = 10;
    public static final int XP_DAILY_CHALLENGE = 30;
    public static final int XP_PERFECT_BONUS = 15;
    public static final int PASS_PERCENT = 60;

    private static final int[] LEVEL_START_XP = {0, 100, 250, 500, 1000, 2000, 4000};
    private static final String[] LEVEL_NAMES = {
            "Beginner", "Apprentice", "Coder", "Developer", "Programmer", "Expert", "Master"};

    public static int levelForXp(int xp) {
        int level = 1;
        for (int i = 0; i < LEVEL_START_XP.length; i++) {
            if (xp >= LEVEL_START_XP[i]) level = i + 1;
        }
        return level;
    }

    public static String levelName(int level) {
        int i = Math.max(1, Math.min(level, LEVEL_NAMES.length)) - 1;
        return LEVEL_NAMES[i];
    }

    /** XP at which the next level starts, or -1 when already at the max level. */
    public static int nextLevelXp(int xp) {
        int level = levelForXp(xp);
        return level >= LEVEL_START_XP.length ? -1 : LEVEL_START_XP[level];
    }

    /** 0..100 progress inside the current level (100 at max level). */
    public static int levelProgressPercent(int xp) {
        int level = levelForXp(xp);
        if (level >= LEVEL_START_XP.length) return 100;
        int start = LEVEL_START_XP[level - 1];
        int end = LEVEL_START_XP[level];
        return (int) (100L * (xp - start) / (end - start));
    }

    public static int percent(int correct, int total) {
        if (total <= 0) return 0;
        return Math.round(100f * correct / total);
    }

    public static boolean isPerfect(int correct, int total) {
        return total > 0 && correct == total;
    }

    /**
     * XP for finishing a quiz. Daily challenge = 30; normal quiz = 10; perfect = +15 bonus;
     * the first time a lesson is passed adds the 20 XP lesson reward.
     */
    public static int quizXp(boolean dailyChallenge, int correct, int total, boolean lessonNewlyCompleted) {
        int xp = dailyChallenge ? XP_DAILY_CHALLENGE : XP_QUIZ;
        if (isPerfect(correct, total)) xp += XP_PERFECT_BONUS;
        if (!dailyChallenge && lessonNewlyCompleted) xp += XP_LESSON;
        return xp;
    }

    /** Streak after learning on {@code today}. Same day keeps it, next day adds one, a gap resets to 1. */
    public static int nextStreak(String lastActiveIso, int currentStreak, LocalDate today) {
        if (lastActiveIso == null || lastActiveIso.isEmpty()) return 1;
        long diff = ChronoUnit.DAYS.between(LocalDate.parse(lastActiveIso), today);
        if (diff <= 0) return Math.max(currentStreak, 1);
        if (diff == 1) return currentStreak + 1;
        return 1;
    }

    /** Streak to show on screen: a streak whose last day is older than yesterday is already broken. */
    public static int displayStreak(String lastActiveIso, int currentStreak, LocalDate today) {
        if (lastActiveIso == null || lastActiveIso.isEmpty()) return 0;
        long diff = ChronoUnit.DAYS.between(LocalDate.parse(lastActiveIso), today);
        return diff > 1 ? 0 : currentStreak;
    }

    public static int progressPercent(int completed, int total) {
        if (total <= 0) return 0;
        return (int) (100L * completed / total);
    }
}

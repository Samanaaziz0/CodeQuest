package com.codequest.app.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Single-row table (id = 1) with the signed-in user's profile and gamification state. */
@Entity(tableName = "user_stats")
public class StatsEntity {
    @PrimaryKey public int id = 1;
    @NonNull public String uid = "";
    public String name;
    public int xp;
    public int currentStreak;
    public int longestStreak;
    public String lastActiveDate;
    public int dailyGoal = 100;
    public String lastDailyChallengeDate;
    public int debugCorrect;
    public String currentLanguage;
}

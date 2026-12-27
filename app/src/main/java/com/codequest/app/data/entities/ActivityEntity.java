package com.codequest.app.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** One row per calendar day (ISO yyyy-MM-dd). Doubles as streak history. */
@Entity(tableName = "daily_activity")
public class ActivityEntity {
    @PrimaryKey @NonNull public String date = "";
    public int xp;
    public int seconds;
    public int lessons;
    public int quizzes;
}

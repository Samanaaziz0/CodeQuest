package com.codequest.app.data.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results")
public class QuizResultEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    /** 0 for daily-challenge attempts. */
    public int lessonId;
    public String language;
    public int correct;
    public int total;
    public int percent;
    public int xpEarned;
    public long timestamp;
    public boolean daily;
}

package com.codequest.app.data.entities;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "lesson_progress",
        foreignKeys = @ForeignKey(entity = LessonEntity.class, parentColumns = "id",
                childColumns = "lessonId", onDelete = ForeignKey.CASCADE),
        indices = @Index("lessonId"))
public class ProgressEntity {
    @PrimaryKey public int lessonId;
    public boolean completed;
    public int bestPercent;
    public int attempts;
    public long completedAt;
}

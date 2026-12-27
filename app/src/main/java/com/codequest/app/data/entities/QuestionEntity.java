package com.codequest.app.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** type is one of MCQ, OUTPUT, ARRANGE, DEBUG, FILL. options are newline-separated. */
@Entity(tableName = "questions",
        foreignKeys = @ForeignKey(entity = LessonEntity.class, parentColumns = "id",
                childColumns = "lessonId", onDelete = ForeignKey.CASCADE),
        indices = @Index("lessonId"))
public class QuestionEntity {
    @PrimaryKey(autoGenerate = true) public long id;
    public int lessonId;
    @NonNull public String type = "MCQ";
    public String prompt;
    public String code;
    public String options;
    public String answer;
    public String explanation;
}

package com.codequest.app.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "lessons")
public class LessonEntity {
    @PrimaryKey public int id;
    @NonNull public String language = "";
    public int orderIndex;
    @NonNull public String title = "";
    public String objectives;
    public String explanation;
    public String syntaxExample;
    public String practicalExample;
    public String note;
}

package com.codequest.app.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "enrollments")
public class EnrollmentEntity {
    @PrimaryKey @NonNull public String language = "";
    public long enrolledAt;
}

package com.codequest.app.data.entities;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "user_achievements")
public class UserAchievementEntity {
    @PrimaryKey @NonNull public String code = "";
    public long unlockedAt;
}

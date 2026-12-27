package com.codequest.app.data.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.codequest.app.data.dao.CurriculumDao;
import com.codequest.app.data.dao.UserDao;
import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.data.entities.EnrollmentEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.QuestionEntity;
import com.codequest.app.data.entities.QuizResultEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.data.entities.UserAchievementEntity;

@Database(entities = {
        LessonEntity.class, QuestionEntity.class, ProgressEntity.class, QuizResultEntity.class,
        ActivityEntity.class, StatsEntity.class, EnrollmentEntity.class, UserAchievementEntity.class
}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    public abstract CurriculumDao curriculumDao();

    public abstract UserDao userDao();

    private static volatile AppDatabase instance;

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "codequest.db").build();
                }
            }
        }
        return instance;
    }
}

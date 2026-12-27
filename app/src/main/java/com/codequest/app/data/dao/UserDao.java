package com.codequest.app.data.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.data.entities.EnrollmentEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.QuizResultEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.data.entities.UserAchievementEntity;

import java.util.List;

@Dao
public interface UserDao {
    // ---- stats
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertStats(StatsEntity stats);

    @Query("SELECT * FROM user_stats WHERE id = 1")
    LiveData<StatsEntity> statsLive();

    @Query("SELECT * FROM user_stats WHERE id = 1")
    StatsEntity statsNow();

    // ---- enrollments
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertEnrollment(EnrollmentEntity e);

    @Query("SELECT * FROM enrollments ORDER BY enrolledAt")
    LiveData<List<EnrollmentEntity>> enrollments();

    // ---- lesson progress
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertProgress(ProgressEntity p);

    @Query("SELECT * FROM lesson_progress")
    LiveData<List<ProgressEntity>> allProgress();

    @Query("SELECT * FROM lesson_progress WHERE lessonId = :lessonId")
    ProgressEntity progressNow(int lessonId);

    @Query("SELECT COUNT(*) FROM lesson_progress WHERE completed = 1")
    int completedCountNow();

    @Query("SELECT COUNT(*) FROM lesson_progress p INNER JOIN lessons l ON p.lessonId = l.id WHERE p.completed = 1 AND l.language = :language")
    int completedCountForLanguage(String language);

    // ---- quiz history
    @Insert
    void insertResult(QuizResultEntity r);

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    LiveData<List<QuizResultEntity>> results();

    // ---- daily activity
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertActivity(ActivityEntity a);

    @Query("SELECT * FROM daily_activity WHERE date = :date")
    ActivityEntity activityNow(String date);

    @Query("SELECT * FROM daily_activity ORDER BY date")
    LiveData<List<ActivityEntity>> allActivity();

    @Query("SELECT COALESCE(SUM(xp), 0) FROM daily_activity WHERE date >= :from")
    int xpSince(String from);

    // ---- achievements
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    long insertAchievement(UserAchievementEntity a);

    @Query("SELECT * FROM user_achievements")
    LiveData<List<UserAchievementEntity>> achievements();

    @Query("SELECT * FROM user_achievements")
    List<UserAchievementEntity> achievementsNow();

    // ---- reset (used when a different account signs in on this device)
    @Query("DELETE FROM lesson_progress") void clearProgress();
    @Query("DELETE FROM quiz_results") void clearResults();
    @Query("DELETE FROM daily_activity") void clearActivity();
    @Query("DELETE FROM user_achievements") void clearAchievements();
    @Query("DELETE FROM enrollments") void clearEnrollments();
}

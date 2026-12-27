package com.codequest.app.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.data.entities.EnrollmentEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.QuizResultEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.data.entities.UserAchievementEntity;
import com.codequest.app.data.repository.AppRepository;

import java.util.List;

/** Activity-scoped ViewModel shared by the dashboard, learn, progress and profile screens. */
public class AppViewModel extends AndroidViewModel {
    private final AppRepository repo;

    public final LiveData<StatsEntity> stats;
    public final LiveData<List<EnrollmentEntity>> enrollments;
    public final LiveData<List<LessonEntity>> allLessons;
    public final LiveData<List<ProgressEntity>> progress;
    public final LiveData<List<QuizResultEntity>> results;
    public final LiveData<List<ActivityEntity>> activity;
    public final LiveData<List<UserAchievementEntity>> achievements;

    public AppViewModel(@NonNull Application app) {
        super(app);
        repo = AppRepository.get(app);
        stats = repo.stats();
        enrollments = repo.enrollments();
        allLessons = repo.allLessons();
        progress = repo.progress();
        results = repo.results();
        activity = repo.activity();
        achievements = repo.achievements();
    }

    public LiveData<LessonEntity> lesson(int id) { return repo.lesson(id); }
    public void enroll(String language) { repo.enroll(language); }
    public void setCurrentLanguage(String language) { repo.setCurrentLanguage(language); }
    public void updateName(String name) { repo.updateName(name); }
    public void updateDailyGoal(int goal) { repo.updateDailyGoal(goal); }
}

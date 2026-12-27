package com.codequest.app.data.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.lifecycle.LiveData;

import com.codequest.app.data.database.AppDatabase;
import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.data.entities.EnrollmentEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.QuestionEntity;
import com.codequest.app.data.entities.QuizResultEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.data.entities.UserAchievementEntity;
import com.codequest.app.models.Achievements;
import com.codequest.app.models.CurriculumJson;
import com.codequest.app.utils.DateHelper;
import com.codequest.app.utils.GameRules;
import com.google.gson.Gson;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Single source of truth for local data. All writes run on one background thread
 * (so they are ordered and never touch the main thread); results are posted back to the main thread.
 */
public final class AppRepository {

    public interface Callback<T> { void onResult(T value); }

    private static volatile AppRepository instance;

    private final Context context;
    private final AppDatabase db;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());

    private AppRepository(Context c) {
        this.context = c.getApplicationContext();
        this.db = AppDatabase.get(context);
    }

    public static AppRepository get(Context c) {
        if (instance == null) {
            synchronized (AppRepository.class) {
                if (instance == null) instance = new AppRepository(c);
            }
        }
        return instance;
    }

    // ------------------------------------------------------------ streams
    public LiveData<StatsEntity> stats() { return db.userDao().statsLive(); }
    public LiveData<List<EnrollmentEntity>> enrollments() { return db.userDao().enrollments(); }
    public LiveData<List<LessonEntity>> allLessons() { return db.curriculumDao().allLessons(); }
    public LiveData<LessonEntity> lesson(int id) { return db.curriculumDao().lessonLive(id); }
    public LiveData<List<ProgressEntity>> progress() { return db.userDao().allProgress(); }
    public LiveData<List<QuizResultEntity>> results() { return db.userDao().results(); }
    public LiveData<List<ActivityEntity>> activity() { return db.userDao().allActivity(); }
    public LiveData<List<UserAchievementEntity>> achievements() { return db.userDao().achievements(); }

    // ------------------------------------------------------------ setup
    /** Loads the bundled curriculum into Room the first time the app runs. */
    public void ensureSeeded() {
        io.execute(() -> {
            if (db.curriculumDao().lessonCount() > 0) return;
            try (InputStreamReader r = new InputStreamReader(
                    context.getAssets().open("curriculum.json"), StandardCharsets.UTF_8)) {
                CurriculumJson cj = new Gson().fromJson(r, CurriculumJson.class);
                List<LessonEntity> lessons = new ArrayList<>();
                List<QuestionEntity> questions = new ArrayList<>();
                for (CurriculumJson.Lesson l : cj.lessons) {
                    LessonEntity e = new LessonEntity();
                    e.id = l.id; e.language = l.language; e.orderIndex = l.order; e.title = l.title;
                    StringBuilder obj = new StringBuilder();
                    for (String o : l.objectives) obj.append("\u2022 ").append(o).append('\n');
                    e.objectives = obj.toString().trim();
                    e.explanation = l.explanation; e.syntaxExample = l.syntax;
                    e.practicalExample = l.practical; e.note = l.note;
                    lessons.add(e);
                    for (CurriculumJson.Question q : l.questions) {
                        QuestionEntity qe = new QuestionEntity();
                        qe.lessonId = l.id; qe.type = q.type; qe.prompt = q.prompt;
                        qe.code = q.code == null ? "" : q.code;
                        qe.options = q.options == null ? "" : String.join("\n", q.options);
                        qe.answer = q.answer == null ? "" : q.answer;
                        qe.explanation = q.explanation;
                        questions.add(qe);
                    }
                }
                db.curriculumDao().insertLessons(lessons);
                db.curriculumDao().insertQuestions(questions);
            } catch (IOException | RuntimeException ex) {
                Log.e("AppRepository", "Failed to seed curriculum", ex);
            }
        });
    }

    /** Ensures the stats row belongs to this account; a different account on the same device starts fresh. */
    public void bindUser(String uid, String name) {
        io.execute(() -> {
            StatsEntity s = db.userDao().statsNow();
            if (s == null || !uid.equals(s.uid)) {
                db.userDao().clearProgress();
                db.userDao().clearResults();
                db.userDao().clearActivity();
                db.userDao().clearAchievements();
                db.userDao().clearEnrollments();
                s = new StatsEntity();
                s.uid = uid;
                s.name = name;
                s.currentLanguage = "python";
                db.userDao().upsertStats(s);
            } else if (s.name == null || s.name.isEmpty()) {
                s.name = name;
                db.userDao().upsertStats(s);
            }
        });
    }

    // ------------------------------------------------------------ profile actions
    public void enroll(String language) {
        io.execute(() -> {
            EnrollmentEntity e = new EnrollmentEntity();
            e.language = language;
            e.enrolledAt = System.currentTimeMillis();
            db.userDao().insertEnrollment(e);
        });
    }

    public void setCurrentLanguage(String language) {
        io.execute(() -> {
            StatsEntity s = db.userDao().statsNow();
            if (s == null) return;
            s.currentLanguage = language;
            db.userDao().upsertStats(s);
        });
    }

    public void updateName(String name) {
        io.execute(() -> {
            StatsEntity s = db.userDao().statsNow();
            if (s == null) return;
            s.name = name;
            db.userDao().upsertStats(s);
            CloudSync.pushScore(context, s, db.userDao().xpSince(DateHelper.weekStart()));
        });
    }

    public void updateDailyGoal(int goal) {
        io.execute(() -> {
            StatsEntity s = db.userDao().statsNow();
            if (s == null) return;
            s.dailyGoal = goal;
            db.userDao().upsertStats(s);
        });
    }

    // ------------------------------------------------------------ quiz
    public void loadQuestions(int lessonId, String language, boolean daily, Callback<List<QuestionEntity>> cb) {
        io.execute(() -> {
            List<QuestionEntity> list;
            if (daily) {
                list = db.curriculumDao().questionsForLanguage(language);
                Collections.shuffle(list);
                if (list.size() > 5) list = new ArrayList<>(list.subList(0, 5));
            } else {
                list = db.curriculumDao().questionsForLesson(lessonId);
            }
            final List<QuestionEntity> result = list;
            main.post(() -> cb.onResult(result));
        });
    }

    /** Records a finished quiz: progress, XP, streak, activity, history, achievements and cloud sync. */
    public void completeQuiz(int lessonId, String language, int correct, int total, int seconds,
                             int debugCorrect, boolean daily, Callback<QuizOutcome> cb) {
        io.execute(() -> {
            QuizOutcome out = new QuizOutcome();
            StatsEntity s = db.userDao().statsNow();
            if (s == null) { s = new StatsEntity(); }
            LocalDate today = LocalDate.now();
            String todayIso = today.toString();

            out.correct = correct; out.total = total; out.daily = daily;
            out.percent = GameRules.percent(correct, total);
            out.perfect = GameRules.isPerfect(correct, total);
            out.passed = out.percent >= GameRules.PASS_PERCENT;

            if (!daily && lessonId > 0) {
                ProgressEntity p = db.userDao().progressNow(lessonId);
                if (p == null) { p = new ProgressEntity(); p.lessonId = lessonId; }
                p.attempts++;
                p.bestPercent = Math.max(p.bestPercent, out.percent);
                if (out.passed && !p.completed) {
                    p.completed = true;
                    p.completedAt = System.currentTimeMillis();
                    out.lessonNewlyCompleted = true;
                }
                db.userDao().upsertProgress(p);
            }

            out.xpEarned = GameRules.quizXp(daily, correct, total, out.lessonNewlyCompleted);
            out.oldLevel = GameRules.levelForXp(s.xp);
            s.xp += out.xpEarned;
            out.newLevel = GameRules.levelForXp(s.xp);
            s.currentStreak = GameRules.nextStreak(s.lastActiveDate, s.currentStreak, today);
            s.longestStreak = Math.max(s.longestStreak, s.currentStreak);
            s.lastActiveDate = todayIso;
            s.debugCorrect += debugCorrect;
            if (daily) s.lastDailyChallengeDate = todayIso;
            db.userDao().upsertStats(s);

            ActivityEntity a = db.userDao().activityNow(todayIso);
            if (a == null) { a = new ActivityEntity(); a.date = todayIso; }
            a.xp += out.xpEarned;
            a.seconds += Math.max(seconds, 1);
            a.quizzes++;
            if (out.lessonNewlyCompleted) a.lessons++;
            db.userDao().upsertActivity(a);

            QuizResultEntity r = new QuizResultEntity();
            r.lessonId = daily ? 0 : lessonId;
            r.language = language; r.correct = correct; r.total = total; r.percent = out.percent;
            r.xpEarned = out.xpEarned; r.timestamp = System.currentTimeMillis(); r.daily = daily;
            db.userDao().insertResult(r);

            unlockAchievements(s, out);
            CloudSync.pushScore(context, s, db.userDao().xpSince(DateHelper.weekStart()));
            main.post(() -> cb.onResult(out));
        });
    }

    private void unlockAchievements(StatsEntity s, QuizOutcome out) {
        Set<String> have = new HashSet<>();
        for (UserAchievementEntity u : db.userDao().achievementsNow()) have.add(u.code);
        for (Achievements.Def d : Achievements.ALL) {
            if (have.contains(d.code) || !isMet(d.code, s, out)) continue;
            UserAchievementEntity u = new UserAchievementEntity();
            u.code = d.code;
            u.unlockedAt = System.currentTimeMillis();
            db.userDao().insertAchievement(u);
            out.unlocked.add(d);
        }
    }

    private boolean isMet(String code, StatsEntity s, QuizOutcome out) {
        switch (code) {
            case "FIRST_LESSON": return db.userDao().completedCountNow() >= 1;
            case "FIRST_QUIZ": return true; // we only get here after a quiz was finished
            case "PERFECT_SCORE": return out.perfect;
            case "STREAK_3": return s.longestStreak >= 3;
            case "STREAK_7": return s.longestStreak >= 7;
            case "STREAK_30": return s.longestStreak >= 30;
            case "PYTHON_BEGINNER": return db.userDao().completedCountForLanguage("python") >= 3;
            case "JAVA_BEGINNER": return db.userDao().completedCountForLanguage("java") >= 3;
            case "DEBUGGING_MASTER": return s.debugCorrect >= 10;
            case "XP_1000": return s.xp >= 1000;
            default: return false;
        }
    }
}

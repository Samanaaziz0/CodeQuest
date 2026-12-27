package com.codequest.app.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codequest.app.R;
import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.data.entities.UserAchievementEntity;
import com.codequest.app.databinding.FragmentHomeBinding;
import com.codequest.app.models.Achievements;
import com.codequest.app.models.Languages;
import com.codequest.app.utils.AvatarUtils;
import com.codequest.app.utils.DateHelper;
import com.codequest.app.utils.GameRules;
import com.codequest.app.utils.SessionManager;
import com.codequest.app.viewmodel.AppViewModel;
import com.google.android.material.button.MaterialButton;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding b;
    private AppViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentHomeBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        vm.stats.observe(getViewLifecycleOwner(), s -> render());
        vm.allLessons.observe(getViewLifecycleOwner(), l -> render());
        vm.progress.observe(getViewLifecycleOwner(), p -> render());
        vm.activity.observe(getViewLifecycleOwner(), a -> render());
        vm.achievements.observe(getViewLifecycleOwner(), a -> render());
        vm.enrollments.observe(getViewLifecycleOwner(), e -> render());

        b.btnAllAchievements.setOnClickListener(v -> go(R.id.achievementsFragment, null));
        b.btnLeaderboard.setOnClickListener(v -> go(R.id.leaderboardFragment, null));
        b.btnSettings.setOnClickListener(v -> go(R.id.settingsFragment, null));
    }

    private void go(int dest, Bundle args) {
        NavHostFragment.findNavController(this).navigate(dest, args);
    }

    private void openLesson(int lessonId) {
        Bundle a = new Bundle();
        a.putInt("lessonId", lessonId);
        go(R.id.lessonFragment, a);
    }

    private void render() {
        if (b == null) return;
        StatsEntity s = vm.stats.getValue();
        List<LessonEntity> lessons = vm.allLessons.getValue();
        if (s == null || lessons == null) return;
        List<ProgressEntity> progress = vm.progress.getValue() == null ? new ArrayList<>() : vm.progress.getValue();
        Set<Integer> done = new HashSet<>();
        for (ProgressEntity p : progress) if (p.completed) done.add(p.lessonId);

        String name = s.name == null || s.name.isEmpty() ? SessionManager.displayName(requireContext()) : s.name;
        String first = name.split(" ")[0];
        b.tvGreeting.setText("Welcome back, " + first + "!");
        AvatarUtils.apply(requireContext(), b.ivAvatar, b.tvAvatarInitial, name);

        int streak = GameRules.displayStreak(s.lastActiveDate, s.currentStreak, LocalDate.now());
        int level = GameRules.levelForXp(s.xp);
        b.tvStreak.setText("\uD83D\uDD25 " + streak + " day" + (streak == 1 ? "" : "s"));
        b.tvXp.setText("\u2B50 " + String.format("%,d", s.xp) + " XP");
        b.tvLevel.setText("\uD83C\uDFC6 Level " + level);
        int next = GameRules.nextLevelXp(s.xp);
        b.tvLevelName.setText(GameRules.levelName(level) + (next < 0 ? " (max level)" : " \u00B7 " + (next - s.xp) + " XP to next level"));
        b.progressLevel.setProgressCompat(GameRules.levelProgressPercent(s.xp), true);

        // Weekly chart + today's XP from stored activity
        Map<String, ActivityEntity> byDate = new HashMap<>();
        if (vm.activity.getValue() != null) for (ActivityEntity a : vm.activity.getValue()) byDate.put(a.date, a);
        List<String> days = DateHelper.lastDays(7);
        float[] vals = new float[7];
        String[] labels = new String[7];
        for (int i = 0; i < 7; i++) {
            ActivityEntity a = byDate.get(days.get(i));
            vals[i] = a == null ? 0 : a.xp;
            labels[i] = DateHelper.shortDay(days.get(i));
        }
        b.chartWeekly.setData(vals, labels);
        int todayXp = (int) vals[6];
        int goal = Math.max(s.dailyGoal, 1);
        b.tvDailyGoal.setText("Daily goal: " + todayXp + " / " + goal + " XP");
        b.progressDaily.setMax(goal);
        b.progressDaily.setProgressCompat(Math.min(todayXp, goal), true);

        int total = lessons.size();
        b.tvOverall.setText("Overall progress: " + done.size() + " / " + total + " lessons");
        b.progressOverall.setProgressCompat(GameRules.progressPercent(done.size(), total), true);

        // Continue learning
        String lang = s.currentLanguage == null ? "python" : s.currentLanguage;
        Languages.Info info = Languages.byId(lang);
        LessonEntity nextLesson = firstIncomplete(lessons, lang, done);
        b.tvContinueLang.setText(info.badge + " " + info.name);
        if (nextLesson != null) {
            b.tvContinueLesson.setText("Lesson " + nextLesson.orderIndex + ": " + nextLesson.title);
            b.cardContinue.setOnClickListener(v -> openLesson(nextLesson.id));
        } else {
            b.tvContinueLesson.setText("All lessons complete \uD83C\uDF89 Pick another track in Learn.");
            b.cardContinue.setOnClickListener(v -> go(R.id.learnFragment, null));
        }

        // Daily challenge (once per day)
        boolean dailyDone = DateHelper.today().equals(s.lastDailyChallengeDate);
        b.tvDailyStatus.setText(dailyDone ? "Completed today \u2705 Come back tomorrow!"
                : "5 mixed questions from " + info.name + ". Keep your streak going!");
        b.btnDaily.setEnabled(!dailyDone);
        b.btnDaily.setOnClickListener(v -> {
            Bundle a = new Bundle();
            a.putBoolean("daily", true);
            a.putString("language", lang);
            go(R.id.quizFragment, a);
        });

        // Recommended lessons: next lesson in each other track (enrolled tracks first)
        b.recommendedContainer.removeAllViews();
        List<Languages.Info> order = new ArrayList<>(Languages.ALL);
        Set<String> enrolled = new HashSet<>();
        if (vm.enrollments.getValue() != null) for (com.codequest.app.data.entities.EnrollmentEntity e : vm.enrollments.getValue()) enrolled.add(e.language);
        Collections.sort(order, (x, y) -> Boolean.compare(enrolled.contains(y.id), enrolled.contains(x.id)));
        int added = 0;
        for (Languages.Info li : order) {
            if (li.id.equals(lang) || added >= 3) continue;
            LessonEntity l = firstIncomplete(lessons, li.id, done);
            if (l == null) continue;
            MaterialButton row = new MaterialButton(requireContext(), null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            row.setText(li.badge + "  " + li.name + " \u00B7 " + l.title);
            row.setAllCaps(false);
            row.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = 8;
            row.setLayoutParams(lp);
            row.setOnClickListener(v -> openLesson(l.id));
            b.recommendedContainer.addView(row);
            added++;
        }

        // Recent achievements
        List<UserAchievementEntity> ach = vm.achievements.getValue() == null
                ? new ArrayList<>() : new ArrayList<>(vm.achievements.getValue());
        Collections.sort(ach, (x, y) -> Long.compare(y.unlockedAt, x.unlockedAt));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(3, ach.size()); i++) {
            Achievements.Def d = Achievements.byCode(ach.get(i).code);
            if (d != null) sb.append(d.badge).append(' ').append(d.title).append('\n');
        }
        b.tvRecentAchievements.setText(sb.length() == 0
                ? "No achievements yet \u2014 finish a quiz to unlock your first one!" : sb.toString().trim());
    }

    private LessonEntity firstIncomplete(List<LessonEntity> lessons, String lang, Set<Integer> done) {
        LessonEntity best = null;
        for (LessonEntity l : lessons) {
            if (!l.language.equals(lang) || done.contains(l.id)) continue;
            if (best == null || l.orderIndex < best.orderIndex) best = l;
        }
        return best;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

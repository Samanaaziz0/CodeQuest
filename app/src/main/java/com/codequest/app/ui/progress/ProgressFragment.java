package com.codequest.app.ui.progress;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codequest.app.R;
import com.codequest.app.data.entities.ActivityEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.QuizResultEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.databinding.FragmentProgressBinding;
import com.codequest.app.models.Achievements;
import com.codequest.app.models.Languages;
import com.codequest.app.utils.DateHelper;
import com.codequest.app.utils.GameRules;
import com.codequest.app.viewmodel.AppViewModel;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ProgressFragment extends Fragment {
    private FragmentProgressBinding b;
    private AppViewModel vm;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentProgressBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        vm.stats.observe(getViewLifecycleOwner(), x -> render());
        vm.allLessons.observe(getViewLifecycleOwner(), x -> render());
        vm.progress.observe(getViewLifecycleOwner(), x -> render());
        vm.results.observe(getViewLifecycleOwner(), x -> render());
        vm.activity.observe(getViewLifecycleOwner(), x -> render());
        vm.achievements.observe(getViewLifecycleOwner(), x -> render());
        b.btnAchievements.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigate(R.id.achievementsFragment));
    }

    private void render() {
        if (b == null) return;
        StatsEntity s = vm.stats.getValue();
        List<LessonEntity> lessons = vm.allLessons.getValue();
        if (s == null || lessons == null) return;

        Set<Integer> done = new HashSet<>();
        if (vm.progress.getValue() != null) for (ProgressEntity p : vm.progress.getValue()) if (p.completed) done.add(p.lessonId);

        int seconds = 0;
        Map<String, ActivityEntity> byDate = new HashMap<>();
        if (vm.activity.getValue() != null) {
            for (ActivityEntity a : vm.activity.getValue()) { seconds += a.seconds; byDate.put(a.date, a); }
        }
        int sum = 0, n = 0;
        if (vm.results.getValue() != null) for (QuizResultEntity r : vm.results.getValue()) { sum += r.percent; n++; }

        b.tvTotalXp.setText("\u2B50 Total XP earned: " + String.format("%,d", s.xp));
        b.tvLearnTime.setText("\u23F1 Learning time: " + (seconds / 60) + " min " + (seconds % 60) + " s");
        b.tvCompleted.setText("\uD83D\uDCD8 Lessons completed: " + done.size() + " / " + lessons.size());
        b.tvAvgScore.setText("\uD83C\uDFAF Quizzes taken: " + n + (n == 0 ? "" : " \u00B7 average score " + Math.round((float) sum / n) + "%"));

        ActivityEntity today = byDate.get(DateHelper.today());
        b.tvTodayActivity.setText("Today: " + (today == null ? 0 : today.xp) + " XP \u00B7 "
                + (today == null ? 0 : today.quizzes) + " quiz(zes) \u00B7 "
                + (today == null ? 0 : today.seconds / 60) + " min");

        List<String> days = DateHelper.lastDays(7);
        float[] vals = new float[7];
        String[] labels = new String[7];
        for (int i = 0; i < 7; i++) {
            ActivityEntity a = byDate.get(days.get(i));
            vals[i] = a == null ? 0 : a.xp;
            labels[i] = DateHelper.shortDay(days.get(i));
        }
        b.chartWeekly.setData(vals, labels);

        b.languageProgressContainer.removeAllViews();
        for (Languages.Info info : Languages.ALL) {
            int total = 0, c = 0;
            for (LessonEntity l : lessons) {
                if (!l.language.equals(info.id)) continue;
                total++;
                if (done.contains(l.id)) c++;
            }
            int pct = GameRules.progressPercent(c, total);
            TextView label = new TextView(requireContext());
            label.setText(info.badge + " " + info.name + " \u2014 " + c + "/" + total + " (" + pct + "%)");
            label.setPadding(0, dp(12), 0, dp(4));
            LinearProgressIndicator bar = new LinearProgressIndicator(requireContext());
            bar.setTrackCornerRadius(dp(6));
            bar.setTrackThickness(dp(10));
            bar.setIndicatorColor(info.color);
            bar.setProgressCompat(pct, true);
            b.languageProgressContainer.addView(label, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            b.languageProgressContainer.addView(bar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        int unlocked = vm.achievements.getValue() == null ? 0 : vm.achievements.getValue().size();
        int totalAch = Achievements.ALL.size();
        b.tvAchProgress.setText("\uD83C\uDFC5 Achievements: " + unlocked + " / " + totalAch);
        b.progressAch.setProgressCompat(GameRules.progressPercent(unlocked, totalAch), true);
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

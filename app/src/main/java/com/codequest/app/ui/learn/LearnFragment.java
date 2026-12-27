package com.codequest.app.ui.learn;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.codequest.app.R;
import com.codequest.app.data.entities.EnrollmentEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.databinding.FragmentLearnBinding;
import com.codequest.app.models.Languages;
import com.codequest.app.utils.GameRules;
import com.codequest.app.viewmodel.AppViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LearnFragment extends Fragment {
    private FragmentLearnBinding b;
    private AppViewModel vm;
    private LessonNodeAdapter adapter;
    private String selected;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentLearnBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        adapter = new LessonNodeAdapter(this::onNodeClick);
        b.rvLessons.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvLessons.setAdapter(adapter);

        b.chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (ids.isEmpty()) return;
            String lang = langForChip(ids.get(0));
            if (lang.equals(selected)) return;
            selected = lang;
            vm.setCurrentLanguage(lang);
            render();
        });
        b.btnEnroll.setOnClickListener(v -> {
            if (selected != null) {
                vm.enroll(selected);
                Toast.makeText(requireContext(), "Enrolled in " + Languages.byId(selected).name + "!", Toast.LENGTH_SHORT).show();
            }
        });

        vm.stats.observe(getViewLifecycleOwner(), s -> {
            if (selected == null && s != null) {
                selected = s.currentLanguage == null ? "python" : s.currentLanguage;
                b.chipGroup.check(chipFor(selected));
            }
            render();
        });
        vm.allLessons.observe(getViewLifecycleOwner(), l -> render());
        vm.progress.observe(getViewLifecycleOwner(), p -> render());
        vm.enrollments.observe(getViewLifecycleOwner(), e -> render());
    }

    private String langForChip(int id) {
        if (id == R.id.chipJava) return "java";
        if (id == R.id.chipCpp) return "cpp";
        if (id == R.id.chipJavascript) return "javascript";
        return "python";
    }

    private int chipFor(String lang) {
        switch (lang) {
            case "java": return R.id.chipJava;
            case "cpp": return R.id.chipCpp;
            case "javascript": return R.id.chipJavascript;
            default: return R.id.chipPython;
        }
    }

    private void render() {
        if (b == null || selected == null) return;
        List<LessonEntity> all = vm.allLessons.getValue();
        if (all == null) return;
        Languages.Info info = Languages.byId(selected);

        List<LessonEntity> lessons = new ArrayList<>();
        for (LessonEntity l : all) if (l.language.equals(selected)) lessons.add(l);
        Collections.sort(lessons, (x, y) -> Integer.compare(x.orderIndex, y.orderIndex));

        Map<Integer, ProgressEntity> prog = new HashMap<>();
        if (vm.progress.getValue() != null) for (ProgressEntity p : vm.progress.getValue()) prog.put(p.lessonId, p);

        int done = 0;
        List<LessonNodeAdapter.Node> nodes = new ArrayList<>();
        boolean currentAssigned = false;
        for (LessonEntity l : lessons) {
            ProgressEntity p = prog.get(l.id);
            boolean completed = p != null && p.completed;
            int best = p == null ? 0 : p.bestPercent;
            int state;
            if (completed) { state = LessonNodeAdapter.DONE; done++; }
            else if (!currentAssigned) { state = LessonNodeAdapter.CURRENT; currentAssigned = true; }
            else state = LessonNodeAdapter.LOCKED;
            nodes.add(new LessonNodeAdapter.Node(l, state, best));
        }
        adapter.submit(nodes);

        int pct = GameRules.progressPercent(done, lessons.size());
        boolean enrolled = false;
        if (vm.enrollments.getValue() != null) {
            for (EnrollmentEntity e : vm.enrollments.getValue()) if (e.language.equals(selected)) enrolled = true;
        }
        b.tvLangTitle.setText(info.badge + " " + info.name);
        b.tvLangDesc.setText(info.description);
        b.tvLangMeta.setText(info.difficulty + " \u00B7 " + info.estimate + " \u00B7 " + lessons.size() + " lessons");
        b.progressLang.setProgressCompat(pct, true);
        b.tvLangProgress.setText(done + " / " + lessons.size() + " completed (" + pct + "%)"
                + (pct == 100 && !lessons.isEmpty() ? "  \uD83C\uDF89 Track complete!" : ""));
        b.btnEnroll.setText(enrolled ? "Enrolled \u2713" : "Enroll in this track");
        b.btnEnroll.setEnabled(!enrolled);
    }

    private void onNodeClick(LessonNodeAdapter.Node n) {
        if (n.state == LessonNodeAdapter.LOCKED) {
            Toast.makeText(requireContext(), "Complete the previous lesson to unlock this one.", Toast.LENGTH_SHORT).show();
            return;
        }
        vm.enroll(n.lesson.language); // starting a lesson enrolls you in its track
        Bundle a = new Bundle();
        a.putInt("lessonId", n.lesson.id);
        NavHostFragment.findNavController(this).navigate(R.id.lessonFragment, a);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

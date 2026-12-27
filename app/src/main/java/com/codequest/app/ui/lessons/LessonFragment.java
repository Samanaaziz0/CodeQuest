package com.codequest.app.ui.lessons;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codequest.app.R;
import com.codequest.app.databinding.FragmentLessonBinding;
import com.codequest.app.models.Languages;
import com.codequest.app.viewmodel.AppViewModel;

public class LessonFragment extends Fragment {
    private FragmentLessonBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentLessonBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        AppViewModel vm = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        int lessonId = getArguments() == null ? 0 : getArguments().getInt("lessonId", 0);
        b.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        vm.lesson(lessonId).observe(getViewLifecycleOwner(), l -> {
            if (l == null || b == null) return;
            Languages.Info info = Languages.byId(l.language);
            b.tvLessonLang.setText(info.badge + " " + info.name + " \u00B7 Lesson " + l.orderIndex);
            b.tvTitle.setText(l.title);
            b.tvObjectives.setText(l.objectives);
            b.tvExplanation.setText(l.explanation);
            b.tvSyntax.setText(l.syntaxExample);
            b.tvPractical.setText(l.practicalExample);
            b.tvNote.setText("\uD83D\uDCA1 Important: " + l.note);
            b.btnStartQuiz.setOnClickListener(v -> {
                Bundle a = new Bundle();
                a.putInt("lessonId", l.id);
                a.putString("language", l.language);
                NavHostFragment.findNavController(this).navigate(R.id.quizFragment, a);
            });
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

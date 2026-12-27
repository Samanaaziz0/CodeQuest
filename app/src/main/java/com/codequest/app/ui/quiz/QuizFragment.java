package com.codequest.app.ui.quiz;

import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.HapticFeedbackConstants;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codequest.app.R;
import com.codequest.app.data.entities.QuestionEntity;
import com.codequest.app.data.repository.QuizOutcome;
import com.codequest.app.databinding.FragmentQuizBinding;
import com.codequest.app.models.Achievements;
import com.codequest.app.utils.GameRules;
import com.codequest.app.utils.QuizChecker;
import com.codequest.app.viewmodel.QuizViewModel;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Handles MCQ, Predict-the-output, Code arrangement, Debugging and Fill-in-the-blank questions. */
public class QuizFragment extends Fragment {
    private FragmentQuizBinding b;
    private QuizViewModel vm;
    private List<QuestionEntity> questions = new ArrayList<>();
    private QuestionEntity current;
    private boolean checked;
    private String selectedOption;
    private final List<String> pool = new ArrayList<>();
    private final List<String> chosen = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentQuizBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(this).get(QuizViewModel.class);
        Bundle a = getArguments();
        int lessonId = a == null ? 0 : a.getInt("lessonId", 0);
        String language = a == null ? "python" : a.getString("language", "python");
        boolean daily = a != null && a.getBoolean("daily", false);
        vm.start(lessonId, language, daily);

        b.btnBack.setOnClickListener(v -> confirmExit());
        requireActivity().getOnBackPressedDispatcher().addCallback(getViewLifecycleOwner(),
                new OnBackPressedCallback(true) {
                    @Override public void handleOnBackPressed() { confirmExit(); }
                });
        b.btnAction.setOnClickListener(v -> onAction());
        b.btnRetry.setOnClickListener(v -> {
            b.resultPanel.setVisibility(View.GONE);
            b.quizContent.setVisibility(View.VISIBLE);
            vm.restart();
        });
        b.btnDone.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        b.etAnswer.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) {}
            @Override public void onTextChanged(CharSequence s, int st, int bf, int c) {}
            @Override public void afterTextChanged(Editable s) {
                if (!checked && current != null && isTyped(current)) b.btnAction.setEnabled(s.toString().trim().length() > 0);
            }
        });

        vm.questions.observe(getViewLifecycleOwner(), qs -> {
            if (qs == null) return;
            questions = qs;
            if (qs.isEmpty()) {
                b.tvPrompt.setText("No questions available yet.");
                b.btnAction.setEnabled(false);
                return;
            }
            if (vm.outcome.getValue() == null) showQuestion();
        });
        vm.outcome.observe(getViewLifecycleOwner(), o -> { if (o != null) showResult(o); });
    }

    private static boolean isTyped(QuestionEntity q) { return q.type.equals("OUTPUT") || q.type.equals("FILL"); }

    private void confirmExit() {
        if (vm.outcome.getValue() != null || questions.isEmpty()) {
            NavHostFragment.findNavController(this).navigateUp();
            return;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Leave this quiz?")
                .setMessage("Your progress in this quiz will be lost.")
                .setNegativeButton("Keep going", null)
                .setPositiveButton("Leave", (d, w) -> NavHostFragment.findNavController(this).navigateUp())
                .show();
    }

    private String typeLabel(String t) {
        switch (t) {
            case "OUTPUT": return "PREDICT THE OUTPUT";
            case "ARRANGE": return "ARRANGE THE CODE";
            case "DEBUG": return "FIND THE BUG";
            case "FILL": return "FILL IN THE BLANK";
            default: return "MULTIPLE CHOICE";
        }
    }

    private void showQuestion() {
        if (b == null || vm.index >= questions.size()) return;
        current = questions.get(vm.index);
        checked = false;
        selectedOption = null;
        b.progress.setProgressCompat((int) (100f * vm.index / questions.size()), true);
        b.tvCounter.setText((vm.index + 1) + " / " + questions.size());
        b.tvTypeBadge.setText(typeLabel(current.type));
        b.tvPrompt.setText(current.prompt);
        boolean hasCode = current.code != null && !current.code.isEmpty();
        b.codeCard.setVisibility(hasCode ? View.VISIBLE : View.GONE);
        b.tvCode.setText(current.code);
        b.feedbackCard.setVisibility(View.GONE);
        b.optionsContainer.removeAllViews();
        b.optionsContainer.setVisibility(View.GONE);
        b.inputLayout.setVisibility(View.GONE);
        b.arrangeContainer.setVisibility(View.GONE);
        b.etAnswer.setText("");
        b.etAnswer.setEnabled(true);
        b.btnAction.setText("Check");
        b.btnAction.setEnabled(false);

        switch (current.type) {
            case "OUTPUT":
            case "FILL":
                b.inputLayout.setVisibility(View.VISIBLE);
                b.inputLayout.setHint(current.type.equals("OUTPUT") ? "Exact output" : "Missing code");
                break;
            case "ARRANGE":
                b.arrangeContainer.setVisibility(View.VISIBLE);
                pool.clear();
                chosen.clear();
                pool.addAll(Arrays.asList(current.options.split("\n", -1)));
                Collections.shuffle(pool);
                renderArrange();
                break;
            default: // MCQ, DEBUG
                b.optionsContainer.setVisibility(View.VISIBLE);
                List<String> opts = new ArrayList<>(Arrays.asList(current.options.split("\n")));
                Collections.shuffle(opts);
                for (String o : opts) b.optionsContainer.addView(makeOption(o));
        }
        animateIn(b.tvPrompt);
    }

    private void animateIn(View v) {
        v.setAlpha(0f);
        v.setTranslationY(24f);
        v.animate().alpha(1f).translationY(0f).setDuration(250).start();
    }

    private MaterialButton makeOption(String text) {
        MaterialButton btn = new MaterialButton(requireContext(), null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setCheckable(true);
        btn.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(8);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> {
            if (checked) return;
            selectedOption = text;
            for (int i = 0; i < b.optionsContainer.getChildCount(); i++) {
                ((MaterialButton) b.optionsContainer.getChildAt(i)).setChecked(b.optionsContainer.getChildAt(i) == v);
            }
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            b.btnAction.setEnabled(true);
        });
        return btn;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private void renderArrange() {
        b.arrangeChosen.removeAllViews();
        b.arrangePool.removeAllViews();
        for (String s : chosen) b.arrangeChosen.addView(makeBlock(s, true));
        for (String s : pool) b.arrangePool.addView(makeBlock(s, false));
        b.btnAction.setEnabled(!checked && pool.isEmpty());
    }

    private MaterialButton makeBlock(String text, boolean inAnswer) {
        MaterialButton btn = new MaterialButton(requireContext(), null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTypeface(android.graphics.Typeface.MONOSPACE);
        btn.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(6);
        btn.setLayoutParams(lp);
        btn.setOnClickListener(v -> {
            if (checked) return;
            if (inAnswer) { chosen.remove(text); pool.add(text); }
            else { pool.remove(text); chosen.add(text); }
            v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            renderArrange();
        });
        return btn;
    }

    // ------------------------------------------------------------ check / next
    private void onAction() {
        if (!checked) {
            checkAnswer();
        } else if (vm.index + 1 >= questions.size()) {
            b.btnAction.setEnabled(false);
            vm.finish();
        } else {
            vm.index++;
            showQuestion();
        }
    }

    private void checkAnswer() {
        String user;
        switch (current.type) {
            case "OUTPUT":
            case "FILL": user = b.etAnswer.getText() == null ? "" : b.etAnswer.getText().toString(); break;
            case "ARRANGE": user = String.join("\n", chosen); break;
            default: user = selectedOption;
        }
        boolean ok = QuizChecker.isCorrect(current, user);
        checked = true;
        if (ok) {
            vm.correct++;
            if (current.type.equals("DEBUG")) vm.debugCorrect++;
        }
        b.etAnswer.setEnabled(false);
        int color = ContextCompat.getColor(requireContext(), ok ? R.color.cq_success : R.color.cq_error);
        b.tvFeedback.setTextColor(color);
        b.tvFeedback.setText(ok ? "\u2705 Correct!" : "\u274C Not quite");
        StringBuilder ex = new StringBuilder();
        if (!ok) {
            if (current.type.equals("ARRANGE")) ex.append("Correct order:\n").append(current.options).append("\n\n");
            else if (isTyped(current)) ex.append("Correct answer: ").append(current.answer.split("~")[0]).append("\n\n");
        }
        ex.append(current.explanation == null ? "" : current.explanation);
        b.tvExplanation.setText(ex.toString());
        b.feedbackCard.setVisibility(View.VISIBLE);
        animateIn(b.feedbackCard);
        b.feedbackCard.performHapticFeedback(ok ? HapticFeedbackConstants.VIRTUAL_KEY : HapticFeedbackConstants.LONG_PRESS);

        // colour the option buttons
        if (b.optionsContainer.getVisibility() == View.VISIBLE) {
            for (int i = 0; i < b.optionsContainer.getChildCount(); i++) {
                MaterialButton mb = (MaterialButton) b.optionsContainer.getChildAt(i);
                String t = mb.getText().toString();
                mb.setClickable(false);
                if (QuizChecker.normalize(t).equals(QuizChecker.normalize(current.answer))) {
                    mb.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.cq_success)));
                    mb.setStrokeWidth(dp(3));
                } else if (t.equals(selectedOption)) {
                    mb.setStrokeColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(), R.color.cq_error)));
                    mb.setStrokeWidth(dp(3));
                }
            }
        }
        boolean last = vm.index + 1 >= questions.size();
        b.btnAction.setText(last ? "Finish" : "Next");
        b.btnAction.setEnabled(true);
    }

    // ------------------------------------------------------------ results
    private void showResult(QuizOutcome o) {
        if (b == null) return;
        b.quizContent.setVisibility(View.GONE);
        b.resultPanel.setVisibility(View.VISIBLE);
        b.tvResultEmoji.setText(o.perfect ? "\uD83C\uDF89" : o.passed ? "\uD83D\uDC4D" : "\uD83D\uDCAA");
        b.tvResultTitle.setText(o.perfect ? "Perfect score!" : o.passed ? "Nice work!" : "Keep practising");
        b.tvScore.setText(o.correct + " / " + o.total + " correct \u00B7 " + o.percent + "%");

        ValueAnimator anim = ValueAnimator.ofInt(0, o.xpEarned);
        anim.setDuration(900);
        anim.addUpdateListener(a -> { if (b != null) b.tvXpEarned.setText("+" + a.getAnimatedValue() + " XP"); });
        anim.start();

        StringBuilder d = new StringBuilder();
        if (o.daily) d.append("Daily challenge complete \u2705\n");
        else if (o.lessonNewlyCompleted) d.append("Lesson completed \u2705 (+" + GameRules.XP_LESSON + " XP)\n");
        else if (!o.passed) d.append("Score at least " + GameRules.PASS_PERCENT + "% to complete this lesson.\n");
        if (o.newLevel > o.oldLevel) d.append("\uD83C\uDF1F Level up! You are now Level " + o.newLevel + " \u2014 " + GameRules.levelName(o.newLevel) + "\n");
        for (Achievements.Def def : o.unlocked) d.append("\uD83C\uDFC5 Achievement unlocked: " + def.badge + " " + def.title + "\n");
        b.tvResultDetails.setText(d.toString().trim());
        b.tvResultEmoji.setScaleX(0f);
        b.tvResultEmoji.setScaleY(0f);
        b.tvResultEmoji.animate().scaleX(1f).scaleY(1f).setDuration(450).start();
        b.getRoot().performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

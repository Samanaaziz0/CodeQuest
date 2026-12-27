package com.codequest.app.ui.profile;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.codequest.app.R;
import com.codequest.app.data.entities.EnrollmentEntity;
import com.codequest.app.data.entities.LessonEntity;
import com.codequest.app.data.entities.ProgressEntity;
import com.codequest.app.data.entities.QuizResultEntity;
import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.databinding.FragmentProfileBinding;
import com.codequest.app.models.Achievements;
import com.codequest.app.models.Languages;
import com.codequest.app.ui.auth.AuthActivity;
import com.codequest.app.utils.AuthManager;
import com.codequest.app.utils.AvatarUtils;
import com.codequest.app.utils.GameRules;
import com.codequest.app.utils.SessionManager;
import com.codequest.app.viewmodel.AppViewModel;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.storage.FirebaseStorage;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDate;

public class ProfileFragment extends Fragment {
    private static final int[] GOALS = {50, 100, 150, 200};

    private FragmentProfileBinding b;
    private AppViewModel vm;

    private final ActivityResultLauncher<String> picker =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) savePhoto(uri);
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentProfileBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        vm = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        vm.stats.observe(getViewLifecycleOwner(), x -> render());
        vm.allLessons.observe(getViewLifecycleOwner(), x -> render());
        vm.progress.observe(getViewLifecycleOwner(), x -> render());
        vm.results.observe(getViewLifecycleOwner(), x -> render());
        vm.enrollments.observe(getViewLifecycleOwner(), x -> render());
        vm.achievements.observe(getViewLifecycleOwner(), x -> render());

        b.btnChangePhoto.setOnClickListener(v -> picker.launch("image/*"));
        b.btnEditName.setOnClickListener(v -> editName());
        b.btnEditGoal.setOnClickListener(v -> editGoal());
        b.btnAchievements.setOnClickListener(v -> go(R.id.achievementsFragment));
        b.btnLeaderboard.setOnClickListener(v -> go(R.id.leaderboardFragment));
        b.btnSettings.setOnClickListener(v -> go(R.id.settingsFragment));
        b.btnSignOut.setOnClickListener(v -> new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Sign out?")
                .setMessage("Your progress stays saved on this device for this account.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Sign out", (d, w) -> {
                    SessionManager.signOut(requireContext());
                    Intent i = new Intent(requireContext(), AuthActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                })
                .show());
    }

    private void go(int dest) { NavHostFragment.findNavController(this).navigate(dest); }

    private void render() {
        if (b == null) return;
        StatsEntity s = vm.stats.getValue();
        if (s == null) return;
        String name = s.name == null || s.name.isEmpty() ? SessionManager.displayName(requireContext()) : s.name;
        int level = GameRules.levelForXp(s.xp);
        b.tvName.setText(name);
        b.tvEmail.setText(SessionManager.email(requireContext()));
        b.tvLevel.setText("Level " + level + " \u00B7 " + GameRules.levelName(level));
        AvatarUtils.apply(requireContext(), b.ivAvatar, b.tvAvatarInitial, name);

        int completed = 0;
        if (vm.progress.getValue() != null) for (ProgressEntity p : vm.progress.getValue()) if (p.completed) completed++;
        int total = vm.allLessons.getValue() == null ? 0 : vm.allLessons.getValue().size();
        int quizzes = 0, sum = 0;
        if (vm.results.getValue() != null) for (QuizResultEntity r : vm.results.getValue()) { quizzes++; sum += r.percent; }
        StringBuilder langs = new StringBuilder();
        if (vm.enrollments.getValue() != null) {
            for (EnrollmentEntity e : vm.enrollments.getValue()) {
                if (langs.length() > 0) langs.append(", ");
                langs.append(Languages.byId(e.language).name);
            }
        }
        int streak = GameRules.displayStreak(s.lastActiveDate, s.currentStreak, LocalDate.now());
        int ach = vm.achievements.getValue() == null ? 0 : vm.achievements.getValue().size();

        b.tvXp.setText("\u2B50 Total XP: " + String.format("%,d", s.xp));
        b.tvStreak.setText("\uD83D\uDD25 Current streak: " + streak + " days");
        b.tvLongest.setText("\uD83C\uDFC5 Longest streak: " + s.longestStreak + " days");
        b.tvLessons.setText("\uD83D\uDCD8 Lessons completed: " + completed + " / " + total);
        b.tvQuizzes.setText("\uD83C\uDFAF Quizzes completed: " + quizzes);
        b.tvAvg.setText("\uD83D\uDCCA Average quiz score: " + (quizzes == 0 ? "\u2014" : Math.round((float) sum / quizzes) + "%"));
        b.tvLanguages.setText("\uD83D\uDCBB Enrolled: " + (langs.length() == 0 ? "none yet" : langs));
        b.tvGoal.setText("\uD83C\uDFAF Daily goal: " + s.dailyGoal + " XP");
        b.tvAchievements.setText("\uD83C\uDFC6 Achievements: " + ach + " / " + Achievements.ALL.size());
    }

    private void editName() {
        TextInputLayout til = new TextInputLayout(requireContext());
        til.setHint("Username");
        TextInputEditText et = new TextInputEditText(til.getContext());
        et.setText(b.tvName.getText());
        til.addView(et);
        til.setPadding(48, 16, 48, 0);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Edit username")
                .setView(til)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (d, w) -> {
                    String n = et.getText() == null ? "" : et.getText().toString().trim();
                    if (n.isEmpty() || n.length() > 40) {
                        Toast.makeText(requireContext(), "Enter 1\u201340 characters.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    vm.updateName(n);
                    FirebaseUser u = AuthManager.currentUser(requireContext());
                    if (u != null) u.updateProfile(new UserProfileChangeRequest.Builder().setDisplayName(n).build());
                })
                .show();
    }

    private void editGoal() {
        StatsEntity s = vm.stats.getValue();
        int checked = 1;
        String[] labels = new String[GOALS.length];
        for (int i = 0; i < GOALS.length; i++) {
            labels[i] = GOALS[i] + " XP per day";
            if (s != null && s.dailyGoal == GOALS[i]) checked = i;
        }
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle("Daily goal")
                .setSingleChoiceItems(labels, checked, (d, which) -> {
                    vm.updateDailyGoal(GOALS[which]);
                    d.dismiss();
                })
                .show();
    }

    /** Copies the chosen photo into app storage, then uploads it to Firebase Storage when configured. */
    private void savePhoto(Uri uri) {
        android.content.Context app = requireContext().getApplicationContext();
        File dest = AvatarUtils.file(app);
        new Thread(() -> {
            try (InputStream in = app.getContentResolver().openInputStream(uri);
                 OutputStream out = new FileOutputStream(dest)) {
                if (in == null) throw new java.io.IOException("No data");
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            } catch (Exception e) {
                Log.w("Profile", "Photo copy failed", e);
                if (isAdded()) requireActivity().runOnUiThread(() ->
                        Toast.makeText(app, "Could not use that photo.", Toast.LENGTH_SHORT).show());
                return;
            }
            if (AuthManager.currentUser(app) != null) {
                FirebaseStorage.getInstance().getReference("avatars/" + FirebaseAuth.getInstance().getUid() + ".jpg")
                        .putFile(Uri.fromFile(dest))
                        .addOnFailureListener(e -> Log.w("Profile", "Avatar upload failed", e));
            }
            if (isAdded()) requireActivity().runOnUiThread(this::render);
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

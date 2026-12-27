package com.codequest.app.ui.settings;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.codequest.app.R;
import com.codequest.app.databinding.FragmentSettingsBinding;
import com.codequest.app.notifications.ReminderScheduler;
import com.codequest.app.utils.NotificationHelper;
import com.codequest.app.utils.Prefs;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;

import java.util.Locale;

public class SettingsFragment extends Fragment {
    private FragmentSettingsBinding b;
    private boolean binding;

    private final ActivityResultLauncher<String> permission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    enableReminder();
                } else {
                    setSwitch(false);
                    Toast.makeText(requireContext(), "Notifications are blocked. Enable them in system settings to get reminders.", Toast.LENGTH_LONG).show();
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentSettingsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        b.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding = true;
        int mode = Prefs.themeMode(requireContext());
        b.rgTheme.check(mode == Prefs.THEME_LIGHT ? R.id.rbLight : mode == Prefs.THEME_DARK ? R.id.rbDark : R.id.rbSystem);
        b.switchDynamic.setChecked(Prefs.dynamicColors(requireContext()));
        b.switchReminder.setChecked(Prefs.reminderEnabled(requireContext()));
        binding = false;
        updateTimeLabel();

        b.rgTheme.setOnCheckedChangeListener((g, id) -> {
            int m = id == R.id.rbLight ? Prefs.THEME_LIGHT : id == R.id.rbDark ? Prefs.THEME_DARK : Prefs.THEME_SYSTEM;
            Prefs.setThemeMode(requireContext(), m); // recreates activities with the new mode
        });
        b.switchDynamic.setOnCheckedChangeListener((v, on) -> {
            if (!binding) Prefs.setDynamicColors(requireContext(), on);
        });
        b.switchReminder.setOnCheckedChangeListener((v, on) -> {
            if (binding) return;
            if (!on) {
                Prefs.setReminderEnabled(requireContext(), false);
                ReminderScheduler.cancel(requireContext());
            } else if (Build.VERSION.SDK_INT >= 33 && !NotificationHelper.canNotify(requireContext())) {
                permission.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                enableReminder();
            }
        });
        b.btnReminderTime.setOnClickListener(v -> {
            MaterialTimePicker picker = new MaterialTimePicker.Builder()
                    .setTimeFormat(TimeFormat.CLOCK_12H)
                    .setHour(Prefs.reminderHour(requireContext()))
                    .setMinute(Prefs.reminderMinute(requireContext()))
                    .setTitleText("Reminder time")
                    .build();
            picker.addOnPositiveButtonClickListener(x -> {
                Prefs.setReminderTime(requireContext(), picker.getHour(), picker.getMinute());
                updateTimeLabel();
                if (Prefs.reminderEnabled(requireContext())) {
                    ReminderScheduler.schedule(requireContext(), picker.getHour(), picker.getMinute());
                }
            });
            picker.show(getChildFragmentManager(), "time");
        });
        b.tvAbout.setText("CodeQuest 1.0.0\nLevel Up Your Coding Skills!");
    }

    private void setSwitch(boolean on) {
        binding = true;
        b.switchReminder.setChecked(on);
        binding = false;
    }

    private void enableReminder() {
        Prefs.setReminderEnabled(requireContext(), true);
        ReminderScheduler.schedule(requireContext(), Prefs.reminderHour(requireContext()), Prefs.reminderMinute(requireContext()));
        setSwitch(true);
        Toast.makeText(requireContext(), "Daily reminder scheduled.", Toast.LENGTH_SHORT).show();
    }

    private void updateTimeLabel() {
        b.btnReminderTime.setText(String.format(Locale.getDefault(), "Reminder time: %02d:%02d",
                Prefs.reminderHour(requireContext()), Prefs.reminderMinute(requireContext())));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

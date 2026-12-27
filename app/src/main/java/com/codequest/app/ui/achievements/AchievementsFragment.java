package com.codequest.app.ui.achievements;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.codequest.app.data.entities.UserAchievementEntity;
import com.codequest.app.databinding.FragmentAchievementsBinding;
import com.codequest.app.viewmodel.AppViewModel;

import java.util.HashMap;
import java.util.Map;

public class AchievementsFragment extends Fragment {
    private FragmentAchievementsBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentAchievementsBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        AppViewModel vm = new ViewModelProvider(requireActivity()).get(AppViewModel.class);
        AchievementAdapter adapter = new AchievementAdapter();
        b.rvAchievements.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvAchievements.setAdapter(adapter);
        b.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        vm.achievements.observe(getViewLifecycleOwner(), list -> {
            Map<String, Long> m = new HashMap<>();
            if (list != null) for (UserAchievementEntity u : list) m.put(u.code, u.unlockedAt);
            adapter.submit(m);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

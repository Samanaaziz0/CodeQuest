package com.codequest.app.ui.leaderboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.codequest.app.databinding.FragmentLeaderboardBinding;
import com.codequest.app.utils.AuthManager;
import com.codequest.app.utils.DateHelper;
import com.codequest.app.utils.SessionManager;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

/** Reads real leaderboard data from Firestore. Nothing is fabricated: no data means an empty state. */
public class LeaderboardFragment extends Fragment {
    private FragmentLeaderboardBinding b;
    private LeaderboardAdapter adapter;
    private boolean weekly = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle state) {
        b = FragmentLeaderboardBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        adapter = new LeaderboardAdapter();
        b.rvLeaderboard.setLayoutManager(new LinearLayoutManager(requireContext()));
        b.rvLeaderboard.setAdapter(adapter);
        b.btnBack.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        b.toggleGroup.check(com.codequest.app.R.id.btnGlobal);
        b.toggleGroup.addOnButtonCheckedListener((g, id, checked) -> {
            if (!checked) return;
            weekly = id == com.codequest.app.R.id.btnWeekly;
            load();
        });
        load();
    }

    private void showMessage(String m) {
        adapter.submit(new ArrayList<>(), "");
        b.tvMessage.setText(m);
        b.tvMessage.setVisibility(View.VISIBLE);
    }

    private void load() {
        if (b == null) return;
        b.tvMessage.setVisibility(View.GONE);
        if (!AuthManager.isConfigured(requireContext())) {
            showMessage("Leaderboards need Firebase. Add google-services.json (see FIREBASE_SETUP.md).");
            return;
        }
        if (AuthManager.currentUser(requireContext()) == null) {
            showMessage("Sign in with an account to see and join the leaderboard.");
            return;
        }
        b.progress.setVisibility(View.VISIBLE);
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        Query q = weekly
                ? db.collection("weeks").document(DateHelper.weekStart()).collection("entries")
                : db.collection("users");
        q.orderBy("xp", Query.Direction.DESCENDING).limit(50).get().addOnCompleteListener(task -> {
            if (b == null) return;
            b.progress.setVisibility(View.INVISIBLE);
            if (!task.isSuccessful()) {
                showMessage("Could not load the leaderboard. Check your connection and Firestore rules.");
                return;
            }
            List<LeaderboardAdapter.Row> rows = new ArrayList<>();
            for (DocumentSnapshot d : task.getResult().getDocuments()) {
                Long xp = d.getLong("xp");
                String name = d.getString("displayName");
                rows.add(new LeaderboardAdapter.Row(d.getId(), name == null ? "Coder" : name, xp == null ? 0 : xp));
            }
            if (rows.isEmpty()) {
                showMessage(weekly ? "No one has earned XP this week yet. Be the first!" : "No scores yet. Finish a quiz to appear here!");
            } else {
                adapter.submit(rows, SessionManager.uid(requireContext()));
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}

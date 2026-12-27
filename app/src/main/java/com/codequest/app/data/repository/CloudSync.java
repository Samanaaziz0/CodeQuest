package com.codequest.app.data.repository;

import android.content.Context;
import android.util.Log;

import com.codequest.app.data.entities.StatsEntity;
import com.codequest.app.utils.AuthManager;
import com.codequest.app.utils.DateHelper;
import com.codequest.app.utils.GameRules;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

/** Pushes a public score summary to Firestore for the leaderboards. No-op when Firebase isn't configured. */
public final class CloudSync {
    private CloudSync() {}

    public static void pushScore(Context c, StatsEntity s, int weeklyXp) {
        if (s == null || "guest".equals(s.uid) || !AuthManager.isConfigured(c)) return;
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || !user.getUid().equals(s.uid)) return;

        String name = (s.name == null || s.name.isEmpty()) ? "Coder" : s.name;
        if (name.length() > 40) name = name.substring(0, 40);

        Map<String, Object> global = new HashMap<>();
        global.put("displayName", name);
        global.put("xp", s.xp);
        global.put("level", GameRules.levelForXp(s.xp));
        global.put("currentStreak", s.currentStreak);
        global.put("longestStreak", s.longestStreak);
        global.put("updatedAt", FieldValue.serverTimestamp());

        Map<String, Object> weekly = new HashMap<>();
        weekly.put("displayName", name);
        weekly.put("xp", weeklyXp);
        weekly.put("updatedAt", FieldValue.serverTimestamp());

        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("users").document(s.uid).set(global, SetOptions.merge())
                .addOnFailureListener(e -> Log.w("CloudSync", "users write failed", e));
        db.collection("weeks").document(DateHelper.weekStart())
                .collection("entries").document(s.uid).set(weekly, SetOptions.merge())
                .addOnFailureListener(e -> Log.w("CloudSync", "weekly write failed", e));
    }
}

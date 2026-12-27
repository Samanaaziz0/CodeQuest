package com.codequest.app.utils;

import android.content.Context;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public final class SessionManager {
    private SessionManager() {}

    public static boolean isSignedIn(Context c) {
        return AuthManager.currentUser(c) != null || Prefs.isGuest(c);
    }

    public static boolean isGuest(Context c) {
        return AuthManager.currentUser(c) == null && Prefs.isGuest(c);
    }

    public static String uid(Context c) {
        FirebaseUser u = AuthManager.currentUser(c);
        return u != null ? u.getUid() : "guest";
    }

    public static String displayName(Context c) {
        FirebaseUser u = AuthManager.currentUser(c);
        if (u == null) return "Guest";
        String n = u.getDisplayName();
        if (n != null && !n.trim().isEmpty()) return n.trim();
        String e = u.getEmail();
        if (e != null && e.contains("@")) return e.substring(0, e.indexOf('@'));
        return "Coder";
    }

    public static String email(Context c) {
        FirebaseUser u = AuthManager.currentUser(c);
        return u != null && u.getEmail() != null ? u.getEmail() : "Local guest account (not synced)";
    }

    public static void signOut(Context c) {
        if (AuthManager.isConfigured(c)) FirebaseAuth.getInstance().signOut();
        Prefs.setGuest(c, false);
    }
}

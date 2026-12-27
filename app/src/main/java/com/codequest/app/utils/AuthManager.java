package com.codequest.app.utils;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/** Firebase is optional at build time; this guards every call so the app never crashes without google-services.json. */
public final class AuthManager {
    private AuthManager() {}

    public static boolean isConfigured(Context c) {
        return !FirebaseApp.getApps(c.getApplicationContext()).isEmpty();
    }

    public static FirebaseUser currentUser(Context c) {
        return isConfigured(c) ? FirebaseAuth.getInstance().getCurrentUser() : null;
    }
}

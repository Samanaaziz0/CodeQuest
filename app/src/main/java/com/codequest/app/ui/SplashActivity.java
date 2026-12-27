package com.codequest.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.codequest.app.R;
import com.codequest.app.ui.auth.AuthActivity;
import com.codequest.app.utils.Prefs;
import com.codequest.app.utils.SessionManager;

public class SplashActivity extends AppCompatActivity {
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        handler.postDelayed(this::route, 1100);
    }

    private void route() {
        boolean signedIn = SessionManager.isSignedIn(this);
        // "Remember me" unchecked: require a fresh sign-in on every cold start.
        if (signedIn && !Prefs.remember(this) && !SessionManager.isGuest(this)) {
            SessionManager.signOut(this);
            signedIn = false;
        }
        Intent next = new Intent(this, signedIn ? MainActivity.class : AuthActivity.class);
        startActivity(next);
        finish();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}

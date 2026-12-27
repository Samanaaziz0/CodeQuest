package com.codequest.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.codequest.app.R;
import com.codequest.app.data.repository.AppRepository;
import com.codequest.app.databinding.ActivityMainBinding;
import com.codequest.app.ui.auth.AuthActivity;
import com.codequest.app.utils.SessionManager;

public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_OPEN_LEARN = "open_learn";

    private ActivityMainBinding b;
    private NavController nav;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!SessionManager.isSignedIn(this)) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
            return;
        }
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        AppRepository.get(this).bindUser(SessionManager.uid(this), SessionManager.displayName(this));

        NavHostFragment host = (NavHostFragment) getSupportFragmentManager().findFragmentById(R.id.navHost);
        nav = host.getNavController();
        NavigationUI.setupWithNavController(b.bottomNav, nav);

        // Hide the bottom bar while inside a lesson or quiz so learners stay focused.
        nav.addOnDestinationChangedListener((controller, destination, args) -> {
            int id = destination.getId();
            boolean focus = id == R.id.lessonFragment || id == R.id.quizFragment;
            b.bottomNav.setVisibility(focus ? View.GONE : View.VISIBLE);
        });
        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (b != null) handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        if (intent != null && intent.getBooleanExtra(EXTRA_OPEN_LEARN, false)) {
            b.bottomNav.setSelectedItemId(R.id.learnFragment);
            intent.removeExtra(EXTRA_OPEN_LEARN);
        }
    }
}

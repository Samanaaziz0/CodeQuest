package com.codequest.app.ui.auth;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.text.Editable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Patterns;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.credentials.Credential;
import androidx.credentials.CredentialManager;
import androidx.credentials.CredentialManagerCallback;
import androidx.credentials.CustomCredential;
import androidx.credentials.GetCredentialRequest;
import androidx.credentials.GetCredentialResponse;
import androidx.credentials.exceptions.GetCredentialCancellationException;
import androidx.credentials.exceptions.GetCredentialException;

import com.codequest.app.R;
import com.codequest.app.data.repository.AppRepository;
import com.codequest.app.databinding.ActivityAuthBinding;
import com.codequest.app.ui.MainActivity;
import com.codequest.app.utils.AuthManager;
import com.codequest.app.utils.Prefs;
import com.codequest.app.utils.SessionManager;
import com.google.android.libraries.identity.googleid.GetGoogleIdOption;
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.auth.UserProfileChangeRequest;

/** Sign in, sign up, forgot password, Google sign-in and email verification in one screen. */
public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding b;
    private boolean signUpMode = false;
    private boolean configured;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        configured = AuthManager.isConfigured(this);

        b.tvConfigWarning.setVisibility(configured ? View.GONE : View.VISIBLE);
        b.btnGuest.setVisibility(configured ? View.GONE : View.VISIBLE);
        b.cbRemember.setChecked(Prefs.remember(this));

        // Google "G" in brand colours (replace with the official asset for release; see Google branding guidelines).
        SpannableString g = new SpannableString("G  Continue with Google");
        g.setSpan(new ForegroundColorSpan(Color.parseColor("#4285F4")), 0, 1, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        b.btnGoogle.setText(g);

        b.btnSubmit.setOnClickListener(v -> submit());
        b.btnGoogle.setOnClickListener(v -> startGoogleSignIn());
        b.tvForgot.setOnClickListener(v -> forgotPassword());
        b.tvSwitch.setOnClickListener(v -> { signUpMode = !signUpMode; applyMode(); });
        b.btnGuest.setOnClickListener(v -> {
            Prefs.setGuest(this, true);
            goMain();
        });
        applyMode();
    }

    private void applyMode() {
        b.tilUsername.setVisibility(signUpMode ? View.VISIBLE : View.GONE);
        b.tvForgot.setVisibility(signUpMode ? View.INVISIBLE : View.VISIBLE);
        b.tvWelcome.setText(signUpMode ? "Create your account" : "Welcome back!");
        b.btnSubmit.setText(signUpMode ? "Create account" : "Sign in");
        b.tvSwitch.setText(signUpMode ? "Already have an account? Sign in" : "New here? Create account");
        clearErrors();
    }

    private void clearErrors() {
        b.tilUsername.setError(null);
        b.tilEmail.setError(null);
        b.tilPassword.setError(null);
    }

    private static String text(Editable e) { return e == null ? "" : e.toString().trim(); }

    private void setLoading(boolean loading) {
        b.progress.setVisibility(loading ? View.VISIBLE : View.INVISIBLE);
        b.btnSubmit.setEnabled(!loading);
        b.btnGoogle.setEnabled(!loading);
    }

    private boolean strongEnough(String p) {
        boolean letter = false, digit = false;
        for (char c : p.toCharArray()) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        return p.length() >= 8 && letter && digit;
    }

    // ------------------------------------------------------------ email / password
    private void submit() {
        clearErrors();
        String name = text(b.etUsername.getText());
        String email = text(b.etEmail.getText());
        String pass = b.etPassword.getText() == null ? "" : b.etPassword.getText().toString();
        boolean ok = true;
        if (signUpMode && name.isEmpty()) { b.tilUsername.setError("Enter a username"); ok = false; }
        if (email.isEmpty()) { b.tilEmail.setError("Email is required"); ok = false; }
        else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) { b.tilEmail.setError("Enter a valid email address"); ok = false; }
        if (pass.isEmpty()) { b.tilPassword.setError("Password is required"); ok = false; }
        else if (signUpMode && !strongEnough(pass)) { b.tilPassword.setError("Use at least 8 characters with letters and numbers"); ok = false; }
        if (!ok) return;
        if (!requireFirebase()) return;

        Prefs.setRemember(this, b.cbRemember.isChecked());
        setLoading(true);
        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (signUpMode) {
            auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) { fail(task.getException()); return; }
                FirebaseUser u = auth.getCurrentUser();
                if (u == null) { setLoading(false); return; }
                UserProfileChangeRequest req = new UserProfileChangeRequest.Builder().setDisplayName(name).build();
                u.updateProfile(req).addOnCompleteListener(x -> verifyThenSignOut(u,
                        "Account created! We sent a verification link to " + email + ". Verify your email, then sign in."));
            });
        } else {
            auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) { fail(task.getException()); return; }
                FirebaseUser u = auth.getCurrentUser();
                if (u != null && !u.isEmailVerified()) {
                    verifyThenSignOut(u, "Your email is not verified yet. We sent a new verification link to "
                            + email + ". Open it, then sign in again.");
                } else {
                    goMain();
                }
            });
        }
    }

    private void verifyThenSignOut(FirebaseUser u, String message) {
        u.sendEmailVerification().addOnCompleteListener(t -> {
            FirebaseAuth.getInstance().signOut();
            setLoading(false);
            signUpMode = false;
            applyMode();
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Verify your email")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        });
    }

    private void forgotPassword() {
        String email = text(b.etEmail.getText());
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            b.tilEmail.setError("Enter your account email first");
            return;
        }
        if (!requireFirebase()) return;
        setLoading(true);
        FirebaseAuth.getInstance().sendPasswordResetEmail(email).addOnCompleteListener(t -> {
            setLoading(false);
            if (t.isSuccessful()) {
                Toast.makeText(this, "If an account exists for " + email + ", a reset link is on its way.", Toast.LENGTH_LONG).show();
            } else {
                fail(t.getException());
            }
        });
    }

    private boolean requireFirebase() {
        if (!configured) {
            Toast.makeText(this, "Firebase is not configured. See FIREBASE_SETUP.md.", Toast.LENGTH_LONG).show();
        }
        return configured;
    }

    // ------------------------------------------------------------ Google (Credential Manager)
    private void startGoogleSignIn() {
        if (!requireFirebase()) return;
        String clientId = getString(R.string.codequest_web_client_id);
        if (clientId.startsWith("YOUR_")) {
            Toast.makeText(this, "Set codequest_web_client_id in strings.xml (see FIREBASE_SETUP.md).", Toast.LENGTH_LONG).show();
            return;
        }
        Prefs.setRemember(this, b.cbRemember.isChecked());
        setLoading(true);
        GetGoogleIdOption option = new GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(clientId)
                .build();
        GetCredentialRequest request = new GetCredentialRequest.Builder().addCredentialOption(option).build();
        CredentialManager.create(this).getCredentialAsync(this, request, new CancellationSignal(),
                ContextCompat.getMainExecutor(this),
                new CredentialManagerCallback<GetCredentialResponse, GetCredentialException>() {
                    @Override
                    public void onResult(GetCredentialResponse response) {
                        handleGoogleCredential(response.getCredential());
                    }

                    @Override
                    public void onError(@NonNull GetCredentialException e) {
                        setLoading(false);
                        if (!(e instanceof GetCredentialCancellationException)) {
                            Toast.makeText(AuthActivity.this, "Google sign-in failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void handleGoogleCredential(Credential credential) {
        if (credential instanceof CustomCredential
                && GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL.equals(credential.getType())) {
            try {
                GoogleIdTokenCredential google = GoogleIdTokenCredential.createFrom(((CustomCredential) credential).getData());
                AuthCredential firebaseCred = GoogleAuthProvider.getCredential(google.getIdToken(), null);
                FirebaseAuth.getInstance().signInWithCredential(firebaseCred).addOnCompleteListener(t -> {
                    if (t.isSuccessful()) goMain(); else fail(t.getException());
                });
                return;
            } catch (Exception e) {
                // fall through to the generic error below
            }
        }
        setLoading(false);
        Toast.makeText(this, "Unsupported Google credential.", Toast.LENGTH_LONG).show();
    }

    // ------------------------------------------------------------ helpers
    private void fail(Exception e) {
        setLoading(false);
        String msg;
        if (e instanceof FirebaseAuthInvalidCredentialsException || e instanceof FirebaseAuthInvalidUserException) {
            msg = "Incorrect email or password.";
        } else if (e instanceof FirebaseAuthUserCollisionException) {
            msg = "An account already exists with this email. Try signing in.";
        } else if (e instanceof FirebaseAuthWeakPasswordException) {
            msg = "That password is too weak.";
        } else if (e instanceof FirebaseNetworkException) {
            msg = "Network error. Check your connection and try again.";
        } else {
            msg = e != null && e.getMessage() != null ? e.getMessage() : "Something went wrong. Please try again.";
        }
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void goMain() {
        Prefs.setGuest(this, !AuthManager.isConfigured(this) || AuthManager.currentUser(this) == null);
        AppRepository.get(this).bindUser(SessionManager.uid(this), SessionManager.displayName(this));
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}

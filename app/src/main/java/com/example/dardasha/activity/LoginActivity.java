package com.example.dardasha.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dardasha.R;
import com.example.dardasha.util.Ui;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;

/* أول شاشة: دخول بالبريد وكلمة السر، مع استرجاع كلمة السر. */
public class LoginActivity extends AppCompatActivity {

    private TextInputLayout email;
    private TextInputLayout password;
    private Button loginButton;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // المستخدم مسجل من قبل: ننتقل مباشرة إلى المحادثات
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            Ui.openAsRoot(this, HomeActivity.class);
            return;
        }

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        View root = findViewById(R.id.root);
        Ui.applyInsets(root, root, root);

        email = findViewById(R.id.emailLayout);
        password = findViewById(R.id.passwordLayout);
        loginButton = findViewById(R.id.loginButton);
        progress = findViewById(R.id.progress);

        loginButton.setOnClickListener(v -> login());
        findViewById(R.id.forgotPassword).setOnClickListener(v -> resetPassword());
        findViewById(R.id.createAccount).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String pass = Ui.rawText(password);
        boolean valid = Ui.requireEmail(email);
        valid &= Ui.require(password, !pass.isEmpty(), R.string.error_password_empty);
        if (!valid) return;

        setLoading(true);
        FirebaseAuth.getInstance().signInWithEmailAndPassword(Ui.text(email), pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Ui.openAsRoot(this, HomeActivity.class);
                        return;
                    }
                    setLoading(false);
                    toast(task.getException() instanceof FirebaseNetworkException
                            ? R.string.error_connection : R.string.error_login);
                });
    }

    private void resetPassword() {
        if (!Ui.requireEmail(email)) return;
        FirebaseAuth.getInstance().sendPasswordResetEmail(Ui.text(email))
                .addOnCompleteListener(this, task ->
                        // نفس الرسالة دائماً، حتى لا يعرف أحد أي بريد مسجل عندنا
                        toast(task.getException() instanceof FirebaseNetworkException
                                ? R.string.error_connection : R.string.reset_sent));
    }

    private void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }

    private void toast(int text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}

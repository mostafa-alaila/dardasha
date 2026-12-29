package com.example.dardasha.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.dardasha.R;
import com.example.dardasha.data.ChatRepository;
import com.example.dardasha.model.User;
import com.example.dardasha.util.Ui;

import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

/* إنشاء حساب: Firebase يحفظ البريد وكلمة السر، ونحن نحفظ الاسم والحالة فقط. */
public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout name;
    private TextInputLayout email;
    private TextInputLayout status;
    private TextInputLayout password;
    private Button registerButton;
    private View progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        View root = findViewById(R.id.root);
        Ui.applyInsets(root, root, root);

        name = findViewById(R.id.nameLayout);
        email = findViewById(R.id.emailLayout);
        status = findViewById(R.id.statusLayout);
        password = findViewById(R.id.passwordLayout);
        registerButton = findViewById(R.id.registerButton);
        progress = findViewById(R.id.progress);

        registerButton.setOnClickListener(v -> register());
        findViewById(R.id.haveAccount).setOnClickListener(v -> finish());
    }

    private void register() {
        String pass = Ui.rawText(password);
        boolean valid = Ui.require(name, !Ui.text(name).isEmpty(), R.string.error_name);
        valid &= Ui.requireEmail(email);
        valid &= Ui.require(password, pass.length() >= 8, R.string.error_password_short);
        if (!valid) return;

        setLoading(true);
        FirebaseAuth.getInstance().createUserWithEmailAndPassword(Ui.text(email), pass)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveProfile(task.getResult().getUser().getUid());
                        return;
                    }
                    setLoading(false);
                    Exception error = task.getException();
                    Log.e("Register", "Create account failed", error);
                    String message = error == null ? null : error.getLocalizedMessage();
                    Toast.makeText(this, message != null ? message : getString(R.string.error_unknown),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void saveProfile(String uid) {
        String statusText = Ui.text(status);
        if (statusText.isEmpty()) statusText = getString(R.string.default_status);

        // إذا فشل الحفظ لا مشكلة: الشاشة الرئيسية تنشئ الملف الناقص (ensureProfile)
        ChatRepository.user(uid).setValue(new User(uid, Ui.text(name), statusText))
                .addOnCompleteListener(this, task -> Ui.openAsRoot(this, HomeActivity.class));
    }

    private void setLoading(boolean loading) {
        registerButton.setEnabled(!loading);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
    }
}

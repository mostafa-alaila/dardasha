package com.example.dardasha.activity;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.dardasha.R;
import com.example.dardasha.data.ChatRepository;
import com.example.dardasha.model.User;
import com.example.dardasha.util.Ui;

import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/* عرض الملف الشخصي وتعديل الاسم والحالة. */
public class ProfileActivity extends AppCompatActivity {

    private TextInputLayout name;
    private TextInputLayout status;
    private TextView avatar;
    private Button saveButton;
    private FirebaseUser account;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        account = FirebaseAuth.getInstance().getCurrentUser();
        if (account == null) {
            Ui.openAsRoot(this, LoginActivity.class);
            return;
        }

        // الشريط العلوي داكن، فنطلب أيقونات بيضاء للساعة والبطارية
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_profile);
        Ui.applyInsets(findViewById(R.id.root), findViewById(R.id.appBar), findViewById(R.id.scroll));

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        avatar = findViewById(R.id.avatar);
        name = findViewById(R.id.nameLayout);
        status = findViewById(R.id.statusLayout);
        saveButton = findViewById(R.id.saveButton);
        ((TextView) findViewById(R.id.email)).setText(account.getEmail());
        saveButton.setOnClickListener(v -> save());

        // بعد تدوير الشاشة يعيد أندرويد ما كتبه المستخدم، فلا نحمّل البيانات فوقه
        if (savedInstanceState == null) {
            load();
        } else {
            avatar.setText(Ui.initial(Ui.text(name)));
        }
    }

    private void load() {
        saveButton.setEnabled(false);
        ChatRepository.user(account.getUid()).get().addOnCompleteListener(this, task -> {
            saveButton.setEnabled(true);
            User user = task.isSuccessful() ? task.getResult().getValue(User.class) : null;
            if (user == null) {
                show(R.string.error_connection);
                return;
            }
            Ui.setText(name, user.getUsername());
            Ui.setText(status, user.getStatus());
            avatar.setText(Ui.initial(user.getUsername()));
        });
    }

    private void save() {
        String newName = Ui.text(name);
        if (!Ui.require(name, !newName.isEmpty(), R.string.error_name)) return;

        saveButton.setEnabled(false);
        ChatRepository.user(account.getUid())
                .setValue(new User(account.getUid(), newName, Ui.text(status)))
                .addOnCompleteListener(this, task -> {
                    saveButton.setEnabled(true);
                    avatar.setText(Ui.initial(newName));
                    show(task.isSuccessful() ? R.string.saved : R.string.error_unknown);
                });
    }

    private void show(int text) {
        Snackbar.make(findViewById(R.id.root), text, Snackbar.LENGTH_LONG).show();
    }
}

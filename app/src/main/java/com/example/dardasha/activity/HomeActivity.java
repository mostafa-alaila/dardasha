package com.example.dardasha.activity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.viewpager2.widget.ViewPager2;

import com.example.dardasha.R;
import com.example.dardasha.adapter.HomePagerAdapter;
import com.example.dardasha.data.ChatRepository;
import com.example.dardasha.util.Ui;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/* الشاشة الرئيسية: تبويب المحادثات وتبويب الأشخاص. */
public class HomeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        FirebaseUser account = FirebaseAuth.getInstance().getCurrentUser();
        if (account == null) {
            Ui.openAsRoot(this, LoginActivity.class);
            return;
        }
        ChatRepository.ensureProfile(account, getString(R.string.default_status));

        // الشريط العلوي داكن، فنطلب أيقونات بيضاء للساعة والبطارية
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_home);
        ViewPager2 pager = findViewById(R.id.pager);
        Ui.applyInsets(findViewById(R.id.root), findViewById(R.id.appBar), pager);

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.inflateMenu(R.menu.home);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            } else if (item.getItemId() == R.id.action_logout) {
                FirebaseAuth.getInstance().signOut();
                Ui.openAsRoot(this, LoginActivity.class);
            }
            return true;
        });

        pager.setAdapter(new HomePagerAdapter(this));
        TabLayout tabs = findViewById(R.id.tabs);
        new TabLayoutMediator(tabs, pager, (tab, position) ->
                tab.setText(position == 0 ? R.string.chats : R.string.people)).attach();

        // زر الإضافة ينقلك إلى الأشخاص لبدء محادثة جديدة
        findViewById(R.id.newChatButton).setOnClickListener(v -> pager.setCurrentItem(1));
    }
}

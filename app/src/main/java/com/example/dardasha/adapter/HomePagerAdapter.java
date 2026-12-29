package com.example.dardasha.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.dardasha.fragment.ChatFragment;
import com.example.dardasha.fragment.PeopleFragment;

/* يعطي كل تبويب الشاشة الخاصة به. */
public class HomePagerAdapter extends FragmentStateAdapter {

    public HomePagerAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        return position == 0 ? new ChatFragment() : new PeopleFragment();
    }

    @Override
    public int getItemCount() {
        return 2;
    }
}

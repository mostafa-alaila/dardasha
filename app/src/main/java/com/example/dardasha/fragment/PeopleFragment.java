package com.example.dardasha.fragment;

import androidx.annotation.NonNull;

import com.example.dardasha.R;
import com.example.dardasha.adapter.UserAdapter;
import com.example.dardasha.data.ChatRepository;
import com.example.dardasha.model.User;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.List;

/* كل المستخدمين ما عدا أنا. الضغط على شخص يفتح المحادثة معه. */
public class PeopleFragment extends UserListFragment {

    @Override
    protected Query createQuery(String myUid) {
        return ChatRepository.people();
    }

    @Override
    protected int emptyText() {
        return R.string.empty_people;
    }

    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        List<UserAdapter.Row> rows = new ArrayList<>();
        for (DataSnapshot child : snapshot.getChildren()) {
            User user = child.getValue(User.class);
            if (user != null && user.getId() != null && !user.getId().equals(myUid)) {
                rows.add(new UserAdapter.Row(user, null));
            }
        }
        showRows(rows);
    }
}

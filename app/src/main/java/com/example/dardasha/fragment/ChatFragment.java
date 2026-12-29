package com.example.dardasha.fragment;

import androidx.annotation.NonNull;

import com.example.dardasha.R;
import com.example.dardasha.adapter.UserAdapter;
import com.example.dardasha.data.ChatRepository;
import com.example.dardasha.model.ChatSummary;
import com.example.dardasha.model.User;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/* محادثاتي، الأحدث أولاً. */
public class ChatFragment extends UserListFragment {

    // أسماء المستخدمين الذين حمّلناهم، حتى لا نطلبهم مع كل رسالة جديدة
    private final Map<String, User> users = new HashMap<>();
    private DataSnapshot latest;

    @Override
    protected Query createQuery(String myUid) {
        users.clear(); // ربما غيّر أحدهم اسمه منذ آخر مرة
        return ChatRepository.chatsOf(myUid);
    }

    @Override
    protected int emptyText() {
        return R.string.empty_chats;
    }

    @Override
    public void onDataChange(@NonNull DataSnapshot snapshot) {
        latest = snapshot;
        boolean missing = false;
        for (DataSnapshot child : snapshot.getChildren()) {
            String uid = child.getKey();
            if (!users.containsKey(uid)) {
                missing = true;
                loadUser(uid);
            }
        }
        if (!missing) render();
    }

    private void loadUser(String uid) {
        ChatRepository.user(uid).get().addOnCompleteListener(task -> {
            User user = task.isSuccessful() ? task.getResult().getValue(User.class) : null;
            // حساب محذوف أو خطأ: نعرض اسماً عاماً بدل إخفاء المحادثة
            if (user == null || user.getId() == null) {
                if (!isAdded()) return;
                user = new User(uid, getString(R.string.unknown_user), "");
            }
            users.put(uid, user);
            render();
        });
    }

    private void render() {
        List<UserAdapter.Row> rows = new ArrayList<>();
        for (DataSnapshot child : latest.getChildren()) {
            User user = users.get(child.getKey());
            ChatSummary chat = child.getValue(ChatSummary.class);
            if (user != null && chat != null) rows.add(new UserAdapter.Row(user, chat));
        }
        Collections.reverse(rows); // Firebase يرتب من الأقدم إلى الأحدث
        showRows(rows);
    }
}

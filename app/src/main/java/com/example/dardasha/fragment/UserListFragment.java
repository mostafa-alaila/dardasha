package com.example.dardasha.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dardasha.R;
import com.example.dardasha.adapter.UserAdapter;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

/*
 الأساس المشترك بين تبويب المحادثات وتبويب الأشخاص:
 قائمة، ومؤشر تحميل، ورسالة إذا كانت القائمة فارغة.
*/
public abstract class UserListFragment extends Fragment implements ValueEventListener {

    protected String myUid;
    private UserAdapter adapter;
    private TextView message;
    private View progress;
    private Query query;

    protected UserListFragment() {
        super(R.layout.fragment_user_list);
    }

    protected abstract Query createQuery(String myUid);

    protected abstract int emptyText();

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        message = view.findViewById(R.id.message);
        progress = view.findViewById(R.id.progress);
        RecyclerView list = view.findViewById(R.id.userList);
        list.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new UserAdapter();
        list.setAdapter(adapter);
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser account = FirebaseAuth.getInstance().getCurrentUser();
        if (account == null) return;
        myUid = account.getUid();
        query = createQuery(myUid);
        query.addValueEventListener(this);
    }

    // إذا نسينا إزالة المستمع يبقى يعمل في الخلفية ويستهلك الذاكرة
    @Override
    public void onStop() {
        super.onStop();
        if (query != null) query.removeEventListener(this);
        query = null;
    }

    protected void showRows(List<UserAdapter.Row> rows) {
        if (getView() == null) return;
        progress.setVisibility(View.GONE);
        adapter.show(rows);
        message.setText(emptyText());
        message.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onCancelled(@NonNull DatabaseError error) {
        Log.e("UserList", error.getMessage());
        if (getView() == null) return;
        progress.setVisibility(View.GONE);
        message.setText(R.string.error_load);
        message.setVisibility(View.VISIBLE);
    }
}

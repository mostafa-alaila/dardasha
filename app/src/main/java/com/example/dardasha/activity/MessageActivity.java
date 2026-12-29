package com.example.dardasha.activity;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.dardasha.R;
import com.example.dardasha.adapter.MessageAdapter;
import com.example.dardasha.data.ChatRepository;
import com.example.dardasha.model.Message;
import com.example.dardasha.model.User;
import com.example.dardasha.util.Ui;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

/* محادثة مع شخص واحد. الرسائل تصل مباشرة بدون تحديث الشاشة. */
public class MessageActivity extends AppCompatActivity {

    private static final String EXTRA_USER_ID = "user_id";
    private static final String EXTRA_USER_NAME = "user_name";

    private String myUid;
    private String otherUid;
    private EditText input;
    private RecyclerView list;
    private View emptyMessage;
    private MessageAdapter adapter;
    private Query query;

    private final ValueEventListener messagesListener = new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            List<Message> messages = new ArrayList<>();
            for (DataSnapshot child : snapshot.getChildren()) {
                Message message = child.getValue(Message.class);
                if (message != null) messages.add(message);
            }
            adapter.show(messages);
            emptyMessage.setVisibility(messages.isEmpty() ? View.VISIBLE : View.GONE);
            if (messages.isEmpty()) return;

            list.scrollToPosition(messages.size() - 1);
            // آخر رسالة من الطرف الآخر والشاشة مفتوحة: إذن قرأناها
            if (otherUid.equals(messages.get(messages.size() - 1).getSender())) {
                ChatRepository.markAsRead(myUid, otherUid);
            }
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            Log.e("Messages", error.getMessage());
            toast(R.string.error_load);
        }
    };

    public static Intent intent(Context context, User user) {
        return new Intent(context, MessageActivity.class)
                .putExtra(EXTRA_USER_ID, user.getId())
                .putExtra(EXTRA_USER_NAME, user.getUsername());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseUser account = FirebaseAuth.getInstance().getCurrentUser();
        otherUid = getIntent().getStringExtra(EXTRA_USER_ID);
        if (account == null || otherUid == null) {
            finish();
            return;
        }
        myUid = account.getUid();
        query = ChatRepository.messages(myUid, otherUid);

        // الشريط العلوي داكن، فنطلب أيقونات بيضاء للساعة والبطارية
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_message);
        Ui.applyInsets(findViewById(R.id.root), findViewById(R.id.appBar), findViewById(R.id.inputBar));

        String name = getIntent().getStringExtra(EXTRA_USER_NAME);
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.avatar)).setText(Ui.initial(name));
        ((TextView) findViewById(R.id.username)).setText(name);

        emptyMessage = findViewById(R.id.emptyMessage);
        input = findViewById(R.id.messageInput);
        findViewById(R.id.sendButton).setOnClickListener(v -> send());

        list = findViewById(R.id.messageList);
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true); // نبدأ من آخر رسالة
        list.setLayoutManager(layoutManager);
        adapter = new MessageAdapter(myUid);
        list.setAdapter(adapter);
    }

    // نستمع للرسائل فقط والشاشة ظاهرة، وهذا يوفر البطارية والإنترنت
    @Override
    protected void onStart() {
        super.onStart();
        if (query != null) query.addValueEventListener(messagesListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (query != null) query.removeEventListener(messagesListener);
    }

    private void send() {
        String text = input.getText().toString().trim();
        if (text.isEmpty()) return;
        input.setText("");
        ChatRepository.send(myUid, otherUid, text).addOnFailureListener(this, error -> {
            Log.e("Messages", "Send failed", error);
            // نعيد النص حتى لا يضيع، إلا إذا بدأ المستخدم رسالة جديدة
            if (input.getText().length() == 0) input.setText(text);
            toast(R.string.error_send);
        });
    }

    private void toast(int text) {
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }
}

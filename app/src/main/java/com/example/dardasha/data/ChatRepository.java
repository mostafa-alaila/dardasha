package com.example.dardasha.data;

import com.example.dardasha.model.User;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ServerValue;

import java.util.HashMap;
import java.util.Map;

/*
 كل التعامل مع Firebase Realtime Database في مكان واحد.

 شكل البيانات:
 users/{uid}                  : الاسم والحالة
 messages/{chatId}/{id}       : رسائل محادثة واحدة، لا يقرؤها إلا طرفاها
 userChats/{uid}/{otherUid}   : ملخص المحادثات لقائمة الشاشة الرئيسية
*/
public final class ChatRepository {

    public static final int MAX_MESSAGE = 2000;
    private static final int MESSAGES_TO_LOAD = 100;
    private static final int PEOPLE_TO_LOAD = 200;

    private ChatRepository() { }

    private static DatabaseReference root() {
        return FirebaseDatabase.getInstance().getReference();
    }

    public static DatabaseReference user(String uid) {
        return root().child("users").child(uid);
    }

    public static Query people() {
        return root().child("users").orderByChild("username").limitToFirst(PEOPLE_TO_LOAD);
    }

    public static Query chatsOf(String uid) {
        return root().child("userChats").child(uid).orderByChild("timestamp");
    }

    public static Query messages(String myUid, String otherUid) {
        return root().child("messages").child(ChatIds.of(myUid, otherUid))
                .limitToLast(MESSAGES_TO_LOAD);
    }

    // نكتب الرسالة والملخصين معاً: إما ينجح الكل أو لا يُكتب شيء
    public static Task<Void> send(String myUid, String otherUid, String text) {
        String chatId = ChatIds.of(myUid, otherUid);
        String messageId = root().child("messages").child(chatId).push().getKey();

        Map<String, Object> message = new HashMap<>();
        message.put("sender", myUid);
        message.put("receiver", otherUid);
        message.put("text", text);
        message.put("timestamp", ServerValue.TIMESTAMP); // وقت السيرفر وليس وقت الهاتف

        Map<String, Object> updates = new HashMap<>();
        updates.put("messages/" + chatId + "/" + messageId, message);
        updates.put("userChats/" + myUid + "/" + otherUid, summary(text, 0));
        updates.put("userChats/" + otherUid + "/" + myUid, summary(text, ServerValue.increment(1)));
        return root().updateChildren(updates);
    }

    private static Map<String, Object> summary(String text, Object unread) {
        Map<String, Object> summary = new HashMap<>();
        summary.put("lastMessage", text);
        summary.put("timestamp", ServerValue.TIMESTAMP);
        summary.put("unread", unread);
        return summary;
    }

    public static void markAsRead(String myUid, String otherUid) {
        root().child("userChats").child(myUid).child(otherUid).child("unread").setValue(0);
    }

    // يتأكد أن للمستخدم ملفاً. وينظف ملفات النسخة القديمة التي كانت تحفظ كلمة السر
    public static void ensureProfile(FirebaseUser account, String defaultStatus) {
        user(account.getUid()).get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists() && !snapshot.hasChild("password") && !snapshot.hasChild("email")) {
                return;
            }
            String name = snapshot.child("username").getValue(String.class);
            String status = snapshot.child("status").getValue(String.class);
            if (name == null || name.isEmpty()) {
                String email = account.getEmail();
                name = email == null ? "User" : email.split("@")[0];
            }
            if (status == null) status = defaultStatus;
            user(account.getUid()).setValue(new User(account.getUid(), limit(name, 50), limit(status, 100)));
        });
    }

    private static String limit(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max);
    }
}

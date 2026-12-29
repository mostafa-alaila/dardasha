package com.example.dardasha.model;

/* سطر في قائمة المحادثات: آخر رسالة ووقتها وعدد الرسائل غير المقروءة. */
public class ChatSummary {

    private String lastMessage;
    private long timestamp;
    private int unread;

    public ChatSummary() { }

    public String getLastMessage() { return lastMessage; }

    public long getTimestamp() { return timestamp; }

    public int getUnread() { return unread; }
}

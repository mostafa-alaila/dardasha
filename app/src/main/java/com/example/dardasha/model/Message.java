package com.example.dardasha.model;

/* رسالة واحدة بين مستخدمين. */
public class Message {

    private String sender;
    private String receiver;
    private String text;
    private long timestamp;

    public Message() { }

    public String getSender() { return sender; }

    public String getReceiver() { return receiver; }

    public String getText() { return text; }

    public long getTimestamp() { return timestamp; }
}

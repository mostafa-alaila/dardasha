package com.example.dardasha.model;

/*
 مستخدم كما يراه باقي المستخدمين.
 لا يوجد بريد ولا كلمة سر هنا: Firebase Authentication يحفظهما بأمان وحده.
*/
public class User {

    private String id;
    private String username;
    private String status;

    // Firebase يحتاج constructor فارغاً حتى يبني الكائن
    public User() { }

    public User(String id, String username, String status) {
        this.id = id;
        this.username = username;
        this.status = status;
    }

    public String getId() { return id; }

    public String getUsername() { return username; }

    public String getStatus() { return status; }
}

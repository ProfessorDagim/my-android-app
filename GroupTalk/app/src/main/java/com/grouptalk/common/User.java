package com.grouptalk.common;

public class User {
    private String id;
    private String email;
    private String name;
    private boolean emailVerified;

    public User() {}

    public User(String id, String email, String name, boolean emailVerified) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.emailVerified = emailVerified;
    }

    public String getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public boolean isEmailVerified() { return emailVerified; }
}

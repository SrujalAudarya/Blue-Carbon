package com.codehunter.bluecarbon;

public class User {
    private String email;
    private long createdAt;

    public User() {
        // Default constructor required for Firebase
    }

    public User(String email, long createdAt) {
        this.email = email;
        this.createdAt = createdAt;
    }

    public String getEmail() {
        return email;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}

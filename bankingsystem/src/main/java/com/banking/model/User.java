package com.banking.model;

public abstract class User {

    private final int id;
    private final String userType;
    private String username;
    private String password;
    private String displayName;

    protected User(int id, String username, String password, String displayName, String userType) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.userType = userType;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getUserType() {
        return userType;
    }
}

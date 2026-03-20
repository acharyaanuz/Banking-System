package com.banking.model;

public class Admin extends User {

    private int accessLevel;

    public Admin(int adminId, String username, String password, int accessLevel) {
        super(adminId, username, password, username, "ADMIN");
        this.accessLevel = accessLevel;
    }

    public int getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(int accessLevel) {
        this.accessLevel = accessLevel;
    }
}

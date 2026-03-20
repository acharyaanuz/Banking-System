package com.banking.model;

import java.time.LocalDate;

public class Staff extends User {

    private String name;
    private String department;
    private String role;
    private LocalDate openDate;

    public Staff(int staffId, String name, String department, String role, String username, String password, LocalDate openDate) {
        super(staffId, username, password, name, "STAFF");
        this.name = name;
        this.department = department;
        this.role = role;
        this.openDate = openDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        setDisplayName(name);
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDate getOpenDate() {
        return openDate;
    }

    public void setOpenDate(LocalDate openDate) {
        this.openDate = openDate;
    }
}

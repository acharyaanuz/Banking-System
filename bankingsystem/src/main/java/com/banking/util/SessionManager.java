package com.banking.util;

import com.banking.model.User;

public final class SessionManager {

    private static User currentUser;
    private static String currentRole;
    private static Integer currentCustomerId;
    private static String currentAccountNumber;

    private SessionManager() {
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static String getCurrentRole() {
        return currentRole;
    }

    public static void setCurrentRole(String role) {
        currentRole = role;
    }

    public static Integer getCurrentCustomerId() {
        return currentCustomerId;
    }

    public static void setCurrentCustomerId(Integer customerId) {
        currentCustomerId = customerId;
    }

    public static String getCurrentAccountNumber() {
        return currentAccountNumber;
    }

    public static void setCurrentAccountNumber(String accountNumber) {
        currentAccountNumber = accountNumber;
    }

    public static void clear() {
        currentUser = null;
        currentRole = null;
        currentCustomerId = null;
        currentAccountNumber = null;
    }
}

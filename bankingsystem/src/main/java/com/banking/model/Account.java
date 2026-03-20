package com.banking.model;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import java.time.LocalDate;

public class Account {

    public enum AccountType {
        SAVINGS,
        CURRENT
    }

    public enum AccountStatus {
        ACTIVE,
        FROZEN,
        CLOSED
    }

    private String accountNumber;
    private int customerId;
    private AccountType accountType;
    private final DoubleProperty balance = new SimpleDoubleProperty();
    private double interestRate;
    private AccountStatus status;
    private LocalDate createdDate;

    public Account(
        String accountNumber,
        int customerId,
        AccountType accountType,
        double balance,
        double interestRate,
        AccountStatus status,
        LocalDate createdDate
    ) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.accountType = accountType;
        this.balance.set(balance);
        this.interestRate = interestRate;
        this.status = status;
        this.createdDate = createdDate;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }

    public double getBalance() {
        return balance.get();
    }

    public void setBalance(double value) {
        if (value < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        balance.set(value);
    }

    public DoubleProperty balanceProperty() {
        return balance;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }
}

package com.banking.controller;

import com.banking.dao.AccountDAO;
import com.banking.model.Account;
import com.banking.util.ValidationUtil;
import java.sql.SQLException;

public class AccountController {

    private final AccountDAO accountDAO = new AccountDAO();

    public Account loadCustomerAccount(int customerId) throws SQLException {
        return accountDAO.getAccountByCustomerId(customerId);
    }

    public Account refreshAccount(String accountNumber) throws SQLException {
        return accountDAO.getAccountByNumber(accountNumber);
    }

    public boolean deposit(Account account, double amount) throws SQLException {
        return accountDAO.deposit(account.getAccountNumber(), amount, "Customer deposit");
    }

    public boolean withdraw(Account account, double amount) throws SQLException {
        ValidationUtil.validateSufficientBalance(amount, account.getBalance());
        return accountDAO.withdraw(account.getAccountNumber(), amount, "Customer withdrawal");
    }

    public boolean transfer(Account account, String targetAccountNumber, double amount) throws SQLException {
        ValidationUtil.requireNonEmpty(targetAccountNumber, "Target account number");
        return accountDAO.transfer(account.getAccountNumber(), targetAccountNumber, amount);
    }
}

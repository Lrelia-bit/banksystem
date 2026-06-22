package model;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountId;
    private String password;
    private String name;
    private double balance;
    private List<Transaction> transactions;
    private boolean isAdmin;

    public Account() {
        this.transactions = new ArrayList<>();
    }

    public Account(String accountId, String password, String name, double balance) {
        this.accountId = accountId;
        this.password = password;
        this.name = name;
        this.balance = balance;
        this.transactions = new ArrayList<>();
        this.isAdmin = false;
    }

    public Account(String accountId, String password, String name, double balance, boolean isAdmin) {
        this.accountId = accountId;
        this.password = password;
        this.name = name;
        this.balance = balance;
        this.transactions = new ArrayList<>();
        this.isAdmin = isAdmin;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void setTransactions(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public void addTransaction(Transaction transaction) {
        this.transactions.add(transaction);
    }
}

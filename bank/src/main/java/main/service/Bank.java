package service;

import model.Account;
import model.Transaction;

import java.util.*;

public class Bank {
    private Map<String, Account> accounts;
    private Account currentUser;
    private static final String ADMIN_ID = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    public Bank() {
        this.accounts = new HashMap<>();
        this.currentUser = null;
        initAdmin();
    }

    private void initAdmin() {
        Account admin = new Account(ADMIN_ID, ADMIN_PASSWORD, "管理员", 0, true);
        accounts.put(ADMIN_ID, admin);
    }

    public boolean login(String accountId, String password) {
        Account account = accounts.get(accountId);
        if (account != null && account.getPassword().equals(password)) {
            currentUser = account;
            return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public Account getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }

    public boolean createAccount(String accountId, String password, String name, double initialBalance) {
        if (accounts.containsKey(accountId)) {
            return false;
        }
        Account account = new Account(accountId, password, name, initialBalance);
        accounts.put(accountId, account);
        return true;
    }

    public boolean deleteAccount(String accountId, String password) {
        Account account = accounts.get(accountId);
        if (account == null) {
            return false;
        }
        if (!account.getPassword().equals(password)) {
            return false;
        }
        if (account.isAdmin()) {
            return false;
        }
        accounts.remove(accountId);
        return true;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }
        if (!currentUser.getPassword().equals(oldPassword)) {
            return false;
        }
        currentUser.setPassword(newPassword);
        return true;
    }

    public boolean deposit(double amount) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }
        currentUser.setBalance(currentUser.getBalance() + amount);
        Transaction tx = new Transaction(Transaction.TYPE_DEPOSIT, amount, "现金存款");
        currentUser.addTransaction(tx);
        return true;
    }

    public boolean withdraw(double amount) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }
        if (currentUser.getBalance() < amount) {
            return false;
        }
        currentUser.setBalance(currentUser.getBalance() - amount);
        Transaction tx = new Transaction(Transaction.TYPE_WITHDRAW, amount, "现金取款");
        currentUser.addTransaction(tx);
        return true;
    }

    public boolean transfer(String targetAccountId, double amount) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }
        if (currentUser.getBalance() < amount) {
            return false;
        }
        Account targetAccount = accounts.get(targetAccountId);
        if (targetAccount == null) {
            return false;
        }
        if (targetAccountId.equals(currentUser.getAccountId())) {
            return false;
        }

        currentUser.setBalance(currentUser.getBalance() - amount);
        Transaction txOut = new Transaction(Transaction.TYPE_TRANSFER_OUT, amount,
                "转账支出", targetAccountId);
        currentUser.addTransaction(txOut);

        targetAccount.setBalance(targetAccount.getBalance() + amount);
        Transaction txIn = new Transaction(Transaction.TYPE_TRANSFER_IN, amount,
                "转账收入", currentUser.getAccountId());
        targetAccount.addTransaction(txIn);

        return true;
    }

    public double getBalance() {
        if (currentUser == null || currentUser.isAdmin()) {
            return 0;
        }
        return currentUser.getBalance();
    }

    public List<Transaction> getTransactionHistory() {
        if (currentUser == null || currentUser.isAdmin()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(currentUser.getTransactions());
    }

    public List<Account> getAllAccounts() {
        List<Account> list = new ArrayList<>(accounts.values());
        list.removeIf(Account::isAdmin);
        return list;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> allTransactions = new ArrayList<>();
        for (Account account : accounts.values()) {
            if (!account.isAdmin()) {
                allTransactions.addAll(account.getTransactions());
            }
        }
        allTransactions.sort(Comparator.comparing(Transaction::getTime).reversed());
        return allTransactions;
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<Account> normalAccounts = getAllAccounts();
        int accountCount = normalAccounts.size();
        double totalBalance = 0;
        for (Account account : normalAccounts) {
            totalBalance += account.getBalance();
        }
        int transactionCount = getAllTransactions().size();

        stats.put("accountCount", accountCount);
        stats.put("totalBalance", totalBalance);
        stats.put("transactionCount", transactionCount);
        return stats;
    }

    public Map<String, Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(Map<String, Account> accounts) {
        this.accounts = accounts;
    }
}

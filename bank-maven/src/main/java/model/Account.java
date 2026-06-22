package model;

public class Account {
    private String accountId;
    private String password;
    private String name;
    private double balance;
    private String accountType;
    private boolean isAdmin;
    private boolean isFrozen;
    private boolean isLocked;
    private int failedAttempts;
    private double dailyLimit;
    private String createTime;

    public Account() {
        this.accountType = "储蓄卡";
        this.isFrozen = false;
        this.isLocked = false;
        this.failedAttempts = 0;
        this.dailyLimit = 50000.0;
    }

    public Account(String accountId, String password, String name, double balance) {
        this();
        this.accountId = accountId;
        this.password = password;
        this.name = name;
        this.balance = balance;
    }

    public Account(String accountId, String password, String name, double balance, boolean isAdmin) {
        this();
        this.accountId = accountId;
        this.password = password;
        this.name = name;
        this.balance = balance;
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

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public boolean isAdmin() {
        return isAdmin;
    }

    public void setAdmin(boolean admin) {
        isAdmin = admin;
    }

    public boolean isFrozen() {
        return isFrozen;
    }

    public void setFrozen(boolean frozen) {
        isFrozen = frozen;
    }

    public boolean isLocked() {
        return isLocked;
    }

    public void setLocked(boolean locked) {
        isLocked = locked;
    }

    public int getFailedAttempts() {
        return failedAttempts;
    }

    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    public double getDailyLimit() {
        return dailyLimit;
    }

    public void setDailyLimit(double dailyLimit) {
        this.dailyLimit = dailyLimit;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}

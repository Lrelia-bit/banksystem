package service;

import dao.AccountDAO;
import dao.FixedDepositDAO;
import dao.OperationLogDAO;
import dao.TransactionDAO;
import model.Account;
import model.FixedDeposit;
import model.OperationLog;
import model.Transaction;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class Bank {
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private OperationLogDAO operationLogDAO;
    private FixedDepositDAO fixedDepositDAO;
    private Account currentUser;
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final double WITHDRAW_FEE_RATE = 0.005;
    private static final double TRANSFER_FEE_RATE = 0.01;

    public Bank() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.operationLogDAO = new OperationLogDAO();
        this.fixedDepositDAO = new FixedDepositDAO();
        this.currentUser = null;
    }

    public boolean login(String accountId, String password) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            return false;
        }

        if (account.isLocked()) {
            logOperation(accountId, "登录尝试", "账号已被锁定");
            return false;
        }

        if (account.isFrozen()) {
            logOperation(accountId, "登录尝试", "账号已被冻结");
            return false;
        }

        if (password.equals(account.getPassword())) {
            accountDAO.resetFailedAttempts(accountId);
            currentUser = account;
            logOperation(accountId, "登录", "登录成功");
            return true;
        } else {
            int failedAttempts = account.getFailedAttempts() + 1;
            boolean locked = failedAttempts >= MAX_FAILED_ATTEMPTS;
            accountDAO.updateFailedAttempts(accountId, failedAttempts, locked);
            String msg = locked ? "密码错误，账号已锁定" : "密码错误";
            logOperation(accountId, "登录尝试", msg);
            return false;
        }
    }

    public void logout() {
        if (currentUser != null) {
            logOperation(currentUser.getAccountId(), "退出", "用户退出登录");
        }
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

    public boolean createAccount(String accountId, String password, String name, double initialBalance, String accountType) {
        Account existing = accountDAO.findById(accountId);
        if (existing != null) {
            return false;
        }
        Account account = new Account();
        account.setAccountId(accountId);
        account.setPassword(password);
        account.setName(name);
        account.setBalance(initialBalance);
        account.setAccountType(accountType);

        boolean success = accountDAO.insert(account);
        if (success) {
            logOperation(this.currentUser.getAccountId(), "开户", "为" + name + "开户，账号：" + accountId);
        }
        return success;
    }

    public boolean deleteAccount(String accountId, String password) {
        Account account = accountDAO.findById(accountId);
        if (account == null) {
            return false;
        }
        if (!password.equals(account.getPassword())) {
            return false;
        }
        if (account.isAdmin()) {
            return false;
        }

        boolean success = accountDAO.delete(accountId);
        if (success) {
            logOperation(this.currentUser.getAccountId(), "销户", "账号：" + accountId + "已销户");
        }
        return success;
    }

    public boolean changePassword(String oldPassword, String newPassword) {
        if (currentUser == null) {
            return false;
        }
        if (!oldPassword.equals(currentUser.getPassword())) {
            return false;
        }
        currentUser.setPassword(newPassword);
        boolean success = accountDAO.update(currentUser);
        if (success) {
            logOperation(currentUser.getAccountId(), "修改密码", "密码已修改");
        }
        return success;
    }

    public boolean deposit(double amount) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }
        double newBalance = currentUser.getBalance() + amount;
        boolean success = accountDAO.updateBalance(currentUser.getAccountId(), newBalance);
        if (success) {
            currentUser.setBalance(newBalance);
            Transaction tx = new Transaction(currentUser.getAccountId(), Transaction.TYPE_DEPOSIT, amount, 0.0, "现金存款");
            transactionDAO.insert(tx);
            logOperation(currentUser.getAccountId(), "存款", "存款" + amount + "元");
        }
        return success;
    }

    public boolean withdraw(double amount) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }

        double todayWithdraw = transactionDAO.getTodayAmount(currentUser.getAccountId(), Transaction.TYPE_WITHDRAW);
        if (todayWithdraw + amount > currentUser.getDailyLimit()) {
            logOperation(currentUser.getAccountId(), "取款", "超过每日限额，取款失败");
            return false;
        }

        double fee = amount * WITHDRAW_FEE_RATE;
        double totalAmount = amount + fee;

        if (currentUser.getBalance() < totalAmount) {
            return false;
        }
        double newBalance = currentUser.getBalance() - totalAmount;
        boolean success = accountDAO.updateBalance(currentUser.getAccountId(), newBalance);
        if (success) {
            currentUser.setBalance(newBalance);
            Transaction tx = new Transaction(currentUser.getAccountId(), Transaction.TYPE_WITHDRAW, amount, fee, "现金取款");
            transactionDAO.insert(tx);
            logOperation(currentUser.getAccountId(), "取款", "取款" + amount + "元，手续费" + fee + "元");
        }
        return success;
    }

    public boolean transfer(String targetAccountId, double amount) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (amount <= 0) {
            return false;
        }

        double todayTransfer = transactionDAO.getTodayAmount(currentUser.getAccountId(), Transaction.TYPE_TRANSFER_OUT);
        if (todayTransfer + amount > currentUser.getDailyLimit()) {
            logOperation(currentUser.getAccountId(), "转账", "超过每日限额，转账失败");
            return false;
        }

        Account targetAccount = accountDAO.findById(targetAccountId);
        if (targetAccount == null) {
            return false;
        }
        if (targetAccountId.equals(currentUser.getAccountId())) {
            return false;
        }

        double fee = amount * TRANSFER_FEE_RATE;
        double totalAmount = amount + fee;

        if (currentUser.getBalance() < totalAmount) {
            return false;
        }

        double newBalanceFrom = currentUser.getBalance() - totalAmount;
        double newBalanceTo = targetAccount.getBalance() + amount;

        boolean successFrom = accountDAO.updateBalance(currentUser.getAccountId(), newBalanceFrom);
        boolean successTo = accountDAO.updateBalance(targetAccountId, newBalanceTo);

        if (successFrom && successTo) {
            currentUser.setBalance(newBalanceFrom);
            Transaction txOut = new Transaction(currentUser.getAccountId(), Transaction.TYPE_TRANSFER_OUT, amount, fee, "转账支出", targetAccountId);
            Transaction txIn = new Transaction(targetAccountId, Transaction.TYPE_TRANSFER_IN, amount, 0.0, "转账收入", currentUser.getAccountId());
            transactionDAO.insert(txOut);
            transactionDAO.insert(txIn);
            logOperation(currentUser.getAccountId(), "转账", "转账给" + targetAccountId + "，金额" + amount + "元，手续费" + fee + "元");
            return true;
        }
        return false;
    }

    public boolean createFixedDeposit(double principal, int term, double rate) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        if (principal <= 0 || currentUser.getBalance() < principal) {
            return false;
        }

        double interest = principal * rate * term / 12;
        double maturityAmount = principal + interest;

        double newBalance = currentUser.getBalance() - principal;
        boolean success = accountDAO.updateBalance(currentUser.getAccountId(), newBalance);

        if (success) {
            currentUser.setBalance(newBalance);

            LocalDate startDate = LocalDate.now();
            LocalDate endDate = startDate.plusMonths(term);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

            FixedDeposit fd = new FixedDeposit();
            fd.setAccountId(currentUser.getAccountId());
            fd.setPrincipal(principal);
            fd.setRate(rate);
            fd.setTerm(term);
            fd.setInterest(interest);
            fd.setMaturityAmount(maturityAmount);
            fd.setStartDate(startDate.format(formatter));
            fd.setEndDate(endDate.format(formatter));
            fd.setStatus("存期中");

            fixedDepositDAO.insert(fd);

            Transaction tx = new Transaction(currentUser.getAccountId(), "开定期", principal, 0.0, "开定期存款" + term + "个月");
            transactionDAO.insert(tx);

            logOperation(currentUser.getAccountId(), "开定期", "本金" + principal + "元，存期" + term + "个月，到期利息" + interest + "元");
            return true;
        }
        return false;
    }

    public boolean withdrawFixedDeposit(int fdId) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }

        FixedDeposit fd = fixedDepositDAO.findById(fdId);
        if (fd == null || !fd.getAccountId().equals(currentUser.getAccountId())) {
            return false;
        }

        if ("已取出".equals(fd.getStatus())) {
            return false;
        }

        LocalDate endDate = LocalDate.parse(fd.getEndDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        boolean isMatured = LocalDate.now().isAfter(endDate) || LocalDate.now().isEqual(endDate);

        double amount = fd.getMaturityAmount();
        double newBalance = currentUser.getBalance() + amount;

        boolean success = accountDAO.updateBalance(currentUser.getAccountId(), newBalance);
        if (success) {
            currentUser.setBalance(newBalance);

            fd.setStatus("已取出");
            fixedDepositDAO.update(fd);

            Transaction tx = new Transaction(currentUser.getAccountId(), "取定期", amount, 0.0, "取出定期存款，本金" + fd.getPrincipal() + "元，利息" + fd.getInterest() + "元");
            transactionDAO.insert(tx);

            String msg = isMatured ? "定期到期取出" : "定期提前取出";
            logOperation(currentUser.getAccountId(), "取定期", msg + "，本金" + fd.getPrincipal() + "元，利息" + fd.getInterest() + "元");
            return true;
        }
        return false;
    }

    public List<FixedDeposit> getFixedDeposits() {
        if (currentUser == null || currentUser.isAdmin()) {
            return null;
        }
        return fixedDepositDAO.findByAccountId(currentUser.getAccountId());
    }

    public double getBalance() {
        if (currentUser == null || currentUser.isAdmin()) {
            return 0;
        }
        Account account = accountDAO.findById(currentUser.getAccountId());
        if (account != null) {
            currentUser.setBalance(account.getBalance());
        }
        return currentUser.getBalance();
    }

    public List<Transaction> getTransactionHistory() {
        if (currentUser == null || currentUser.isAdmin()) {
            return null;
        }
        return transactionDAO.findByAccountId(currentUser.getAccountId());
    }

    public List<Transaction> getTransactionHistoryByDateRange(String startDate, String endDate) {
        if (currentUser == null || currentUser.isAdmin()) {
            return null;
        }
        return transactionDAO.findByAccountIdAndDateRange(currentUser.getAccountId(), startDate, endDate);
    }

    public Map<String, Double> getStatistics(String startDate, String endDate) {
        Map<String, Double> stats = new HashMap<>();
        if (currentUser == null || currentUser.isAdmin()) {
            return stats;
        }

        double income = transactionDAO.getTotalByTypeAndDateRange(currentUser.getAccountId(), Transaction.TYPE_DEPOSIT, startDate, endDate);
        income += transactionDAO.getTotalByTypeAndDateRange(currentUser.getAccountId(), Transaction.TYPE_TRANSFER_IN, startDate, endDate);

        double outcome = transactionDAO.getTotalByTypeAndDateRange(currentUser.getAccountId(), Transaction.TYPE_WITHDRAW, startDate, endDate);
        outcome += transactionDAO.getTotalByTypeAndDateRange(currentUser.getAccountId(), Transaction.TYPE_TRANSFER_OUT, startDate, endDate);

        stats.put("income", income);
        stats.put("outcome", outcome);
        stats.put("net", income - outcome);

        return stats;
    }

    public boolean freezeAccount(String accountId, boolean frozen) {
        if (!isAdmin()) {
            return false;
        }
        boolean success = accountDAO.freezeAccount(accountId, frozen);
        if (success) {
            String op = frozen ? "冻结" : "解冻";
            logOperation(currentUser.getAccountId(), "账户管理", op + "账号：" + accountId);
        }
        return success;
    }

    public boolean unlockAccount(String accountId) {
        if (!isAdmin()) {
            return false;
        }
        boolean success = accountDAO.updateFailedAttempts(accountId, 0, false);
        if (success) {
            logOperation(currentUser.getAccountId(), "账户管理", "解锁账号：" + accountId);
        }
        return success;
    }

    public boolean setDailyLimit(double dailyLimit) {
        if (currentUser == null || currentUser.isAdmin()) {
            return false;
        }
        boolean success = accountDAO.updateDailyLimit(currentUser.getAccountId(), dailyLimit);
        if (success) {
            currentUser.setDailyLimit(dailyLimit);
            logOperation(currentUser.getAccountId(), "设置限额", "每日限额设置为：" + dailyLimit + "元");
        }
        return success;
    }

    public List<Account> getAllAccounts() {
        return accountDAO.findAll();
    }

    public List<Transaction> getAllTransactions() {
        return transactionDAO.findAll();
    }

    public List<OperationLog> getAllOperationLogs() {
        return operationLogDAO.findAll();
    }

    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("accountCount", accountDAO.getAccountCount());
        stats.put("totalBalance", accountDAO.getTotalBalance());
        stats.put("transactionCount", transactionDAO.getTransactionCount());
        return stats;
    }

    private void logOperation(String accountId, String operation, String details) {
        try {
            OperationLog log = new OperationLog(accountId, operation, details);
            operationLogDAO.insert(log);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package util;

import model.Account;
import model.FixedDeposit;
import model.OperationLog;
import model.Transaction;
import service.Bank;

import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class MenuUtil {
    private static Scanner scanner = new Scanner(System.in);
    private Bank bank;

    public MenuUtil(Bank bank) {
        this.bank = bank;
    }

    public void mainMenu() {
        while (true) {
            System.out.println("\n========== 银行账户管理系统 ==========");
            System.out.println("1. 登录");
            System.out.println("2. 退出系统");
            System.out.println("=====================================");
            System.out.print("请选择: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    login();
                    break;
                case "2":
                    System.out.println("感谢使用！");
                    return;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }

    private void login() {
        System.out.print("请输入账号: ");
        String accountId = scanner.nextLine();
        System.out.print("请输入密码: ");
        String password = scanner.nextLine();

        if (bank.login(accountId, password)) {
            System.out.println("登录成功！欢迎 " + bank.getCurrentUser().getName());
            if (bank.isAdmin()) {
                adminMenu();
            } else {
                userMenu();
            }
        } else {
            Account account = bank.getCurrentUser();
            if (account != null && account.isLocked()) {
                System.out.println("账号已被锁定，请联系管理员解锁！");
            } else if (account != null && account.isFrozen()) {
                System.out.println("账号已被冻结，请联系管理员解冻！");
            } else {
                System.out.println("账号或密码错误！");
            }
        }
    }

    private void userMenu() {
        while (true) {
            System.out.println("\n---------- 用户菜单 ----------");
            System.out.println("1. 查询余额");
            System.out.println("2. 存款");
            System.out.println("3. 取款");
            System.out.println("4. 转账");
            System.out.println("5. 查看交易记录");
            System.out.println("6. 日期范围查询");
            System.out.println("7. 收入支出统计");
            System.out.println("8. 导出交易记录");
            System.out.println("9. 定期存款");
            System.out.println("10. 设置每日限额");
            System.out.println("11. 修改密码");
            System.out.println("12. 销户");
            System.out.println("13. 退出登录");
            System.out.println("----------------------------");
            System.out.print("请选择: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    queryBalance();
                    break;
                case "2":
                    deposit();
                    break;
                case "3":
                    withdraw();
                    break;
                case "4":
                    transfer();
                    break;
                case "5":
                    viewTransactions();
                    break;
                case "6":
                    queryByDateRange();
                    break;
                case "7":
                    viewStatistics();
                    break;
                case "8":
                    exportTransactions();
                    break;
                case "9":
                    fixedDepositMenu();
                    break;
                case "10":
                    setDailyLimit();
                    break;
                case "11":
                    changePassword();
                    break;
                case "12":
                    deleteAccount();
                    return;
                case "13":
                    bank.logout();
                    System.out.println("已退出登录");
                    return;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }

    private void adminMenu() {
        while (true) {
            System.out.println("\n---------- 管理员菜单 ----------");
            System.out.println("1. 开户");
            System.out.println("2. 查看所有账户");
            System.out.println("3. 查看所有交易记录");
            System.out.println("4. 查看操作日志");
            System.out.println("5. 账户统计");
            System.out.println("6. 冻结/解冻账户");
            System.out.println("7. 解锁账户");
            System.out.println("8. 修改密码");
            System.out.println("9. 退出登录");
            System.out.println("-------------------------------");
            System.out.print("请选择: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    createAccount();
                    break;
                case "2":
                    viewAllAccounts();
                    break;
                case "3":
                    viewAllTransactions();
                    break;
                case "4":
                    viewOperationLogs();
                    break;
                case "5":
                    viewAdminStatistics();
                    break;
                case "6":
                    freezeAccount();
                    break;
                case "7":
                    unlockAccount();
                    break;
                case "8":
                    changePassword();
                    break;
                case "9":
                    bank.logout();
                    System.out.println("已退出登录");
                    return;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }

    private void createAccount() {
        System.out.print("请输入新账号: ");
        String accountId = scanner.nextLine();
        System.out.print("请输入密码: ");
        String password = scanner.nextLine();
        System.out.print("请输入姓名: ");
        String name = scanner.nextLine();
        System.out.print("请输入初始余额: ");
        try {
            double balance = Double.parseDouble(scanner.nextLine());
            System.out.print("请选择账户类型(1.储蓄卡 2.信用卡): ");
            String typeChoice = scanner.nextLine();
            String accountType = typeChoice.equals("2") ? "信用卡" : "储蓄卡";

            if (balance < 0) {
                System.out.println("初始余额不能为负数！");
                return;
            }
            if (bank.createAccount(accountId, password, name, balance, accountType)) {
                System.out.println("开户成功！");
            } else {
                System.out.println("开户失败！账号可能已存在。");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入金额格式不正确！");
        }
    }

    private void queryBalance() {
        Account user = bank.getCurrentUser();
        System.out.println("当前余额: " + bank.getBalance() + " 元");
        System.out.println("账户类型: " + user.getAccountType());
        System.out.println("每日限额: " + user.getDailyLimit() + " 元");
    }

    private void deposit() {
        System.out.print("请输入存款金额: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("存款金额必须大于0！");
                return;
            }
            if (bank.deposit(amount)) {
                System.out.println("存款成功！当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("存款失败！");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入金额格式不正确！");
        }
    }

    private void withdraw() {
        System.out.print("请输入取款金额: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("取款金额必须大于0！");
                return;
            }
            if (bank.withdraw(amount)) {
                double fee = amount * 0.005;
                System.out.println("取款成功！扣除手续费 " + String.format("%.2f", fee) + " 元");
                System.out.println("当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("取款失败！余额可能不足或超过每日限额。");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入金额格式不正确！");
        }
    }

    private void transfer() {
        System.out.print("请输入对方账号: ");
        String targetAccountId = scanner.nextLine();
        System.out.print("请输入转账金额: ");
        try {
            double amount = Double.parseDouble(scanner.nextLine());
            if (amount <= 0) {
                System.out.println("转账金额必须大于0！");
                return;
            }
            if (bank.transfer(targetAccountId, amount)) {
                double fee = amount * 0.01;
                System.out.println("转账成功！扣除手续费 " + String.format("%.2f", fee) + " 元");
                System.out.println("当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("转账失败！可能原因：对方账号不存在、余额不足、超过每日限额或不能转给自己。");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入金额格式不正确！");
        }
    }

    private void viewTransactions() {
        List<Transaction> transactions = bank.getTransactionHistory();
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("暂无交易记录！");
            return;
        }
        System.out.println("\n========== 交易明细 ==========");
        for (Transaction tx : transactions) {
            System.out.println(tx);
        }
        System.out.println("==============================");
    }

    private void queryByDateRange() {
        System.out.print("请输入开始日期(YYYY-MM-DD): ");
        String startDate = scanner.nextLine();
        System.out.print("请输入结束日期(YYYY-MM-DD): ");
        String endDate = scanner.nextLine();

        List<Transaction> transactions = bank.getTransactionHistoryByDateRange(startDate, endDate);
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("指定日期范围内无交易记录！");
            return;
        }
        System.out.println("\n========== 交易明细 ==========");
        for (Transaction tx : transactions) {
            System.out.println(tx);
        }
        System.out.println("==============================");
    }

    private void viewStatistics() {
        System.out.print("请输入开始日期(YYYY-MM-DD): ");
        String startDate = scanner.nextLine();
        System.out.print("请输入结束日期(YYYY-MM-DD): ");
        String endDate = scanner.nextLine();

        Map<String, Double> stats = bank.getStatistics(startDate, endDate);
        System.out.println("\n========== 收支统计 ==========");
        System.out.println("收入: " + stats.get("income") + " 元");
        System.out.println("支出: " + stats.get("outcome") + " 元");
        System.out.println("净收益: " + stats.get("net") + " 元");
        System.out.println("==============================");
    }

    private void exportTransactions() {
        List<Transaction> transactions = bank.getTransactionHistory();
        if (transactions == null || transactions.isEmpty()) {
            System.out.println("暂无交易记录可导出！");
            return;
        }

        System.out.print("请输入导出文件路径(如: d:\\transactions.csv): ");
        String filePath = scanner.nextLine();

        if (ExportUtil.exportTransactionsToCsv(transactions, filePath)) {
            System.out.println("导出成功！");
        } else {
            System.out.println("导出失败！");
        }
    }

    private void fixedDepositMenu() {
        while (true) {
            System.out.println("\n---------- 定期存款菜单 ----------");
            System.out.println("1. 开定期存款");
            System.out.println("2. 查看定期存款");
            System.out.println("3. 取出定期存款");
            System.out.println("4. 返回上级菜单");
            System.out.println("----------------------------------");
            System.out.print("请选择: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    createFixedDeposit();
                    break;
                case "2":
                    viewFixedDeposits();
                    break;
                case "3":
                    withdrawFixedDeposit();
                    break;
                case "4":
                    return;
                default:
                    System.out.println("无效选择！");
            }
        }
    }

    private void createFixedDeposit() {
        System.out.print("请输入存款本金: ");
        try {
            double principal = Double.parseDouble(scanner.nextLine());
            if (principal <= 0) {
                System.out.println("本金必须大于0！");
                return;
            }

            System.out.print("请选择存期(1.3个月 2.6个月 3.12个月 4.24个月): ");
            String termChoice = scanner.nextLine();
            int term;
            double rate;
            switch (termChoice) {
                case "1":
                    term = 3;
                    rate = 0.015;
                    break;
                case "2":
                    term = 6;
                    rate = 0.025;
                    break;
                case "3":
                    term = 12;
                    rate = 0.035;
                    break;
                case "4":
                    term = 24;
                    rate = 0.045;
                    break;
                default:
                    System.out.println("无效选择！");
                    return;
            }

            double interest = principal * rate * term / 12;
            double maturityAmount = principal + interest;

            System.out.println("\n定期存款信息：");
            System.out.println("本金: " + principal + " 元");
            System.out.println("存期: " + term + " 个月");
            System.out.println("年利率: " + (rate * 100) + "%");
            System.out.println("到期利息: " + String.format("%.2f", interest) + " 元");
            System.out.println("到期本息: " + String.format("%.2f", maturityAmount) + " 元");

            System.out.print("确认开设定期存款吗？(yes/no): ");
            String confirm = scanner.nextLine();
            if (!confirm.equalsIgnoreCase("yes")) {
                System.out.println("已取消");
                return;
            }

            if (bank.createFixedDeposit(principal, term, rate)) {
                System.out.println("定期存款开设成功！当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("开设失败！余额可能不足。");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入格式不正确！");
        }
    }

    private void viewFixedDeposits() {
        List<FixedDeposit> fds = bank.getFixedDeposits();
        if (fds == null || fds.isEmpty()) {
            System.out.println("暂无定期存款！");
            return;
        }
        System.out.println("\n========== 定期存款 ==========");
        for (FixedDeposit fd : fds) {
            System.out.println("ID: " + fd.getId() + " | " + fd);
        }
        System.out.println("==============================");
    }

    private void withdrawFixedDeposit() {
        viewFixedDeposits();
        System.out.print("请输入要取出的定期存款ID: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());
            if (bank.withdrawFixedDeposit(id)) {
                System.out.println("取出成功！当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("取出失败！");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入格式不正确！");
        }
    }

    private void setDailyLimit() {
        System.out.print("请输入每日限额: ");
        try {
            double limit = Double.parseDouble(scanner.nextLine());
            if (limit < 0) {
                System.out.println("限额不能为负数！");
                return;
            }
            if (bank.setDailyLimit(limit)) {
                System.out.println("设置成功！每日限额已设置为: " + limit + " 元");
            } else {
                System.out.println("设置失败！");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入格式不正确！");
        }
    }

    private void changePassword() {
        System.out.print("请输入原密码: ");
        String oldPassword = scanner.nextLine();
        System.out.print("请输入新密码: ");
        String newPassword = scanner.nextLine();
        System.out.print("请再次输入新密码: ");
        String confirmPassword = scanner.nextLine();

        if (!newPassword.equals(confirmPassword)) {
            System.out.println("两次输入的密码不一致！");
            return;
        }

        if (bank.changePassword(oldPassword, newPassword)) {
            System.out.println("密码修改成功！");
        } else {
            System.out.println("密码修改失败，原密码可能不正确！");
        }
    }

    private void deleteAccount() {
        Account current = bank.getCurrentUser();
        System.out.print("请输入密码确认销户: ");
        String password = scanner.nextLine();

        if (!password.equals(current.getPassword())) {
            System.out.println("密码错误，销户失败！");
            return;
        }

        System.out.print("确认要销户吗？(yes/no): ");
        String confirm = scanner.nextLine();
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("已取消销户");
            return;
        }

        if (bank.deleteAccount(current.getAccountId(), password)) {
            System.out.println("销户成功！");
            bank.logout();
        } else {
            System.out.println("销户失败！");
        }
    }

    private void viewAllAccounts() {
        List<Account> accounts = bank.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("暂无账户！");
            return;
        }
        System.out.println("\n========== 所有账户 ==========");
        System.out.printf("%-15s %-10s %-10s %-10s %-8s %-8s\n",
                "账号", "姓名", "余额", "类型", "冻结", "锁定");
        System.out.println("-------------------------------------------------------------");
        for (Account account : accounts) {
            System.out.printf("%-15s %-10s %-10.2f %-10s %-8s %-8s\n",
                    account.getAccountId(),
                    account.getName(),
                    account.getBalance(),
                    account.getAccountType(),
                    account.isFrozen() ? "是" : "否",
                    account.isLocked() ? "是" : "否");
        }
        System.out.println("==============================");
    }

    private void viewAllTransactions() {
        List<Transaction> transactions = bank.getAllTransactions();
        if (transactions.isEmpty()) {
            System.out.println("暂无交易记录！");
            return;
        }
        System.out.println("\n========== 所有交易记录 ==========");
        for (Transaction tx : transactions) {
            System.out.println(tx);
        }
        System.out.println("=================================");
    }

    private void viewOperationLogs() {
        List<OperationLog> logs = bank.getAllOperationLogs();
        if (logs.isEmpty()) {
            System.out.println("暂无操作日志！");
            return;
        }
        System.out.println("\n========== 操作日志 ==========");
        for (OperationLog log : logs) {
            System.out.println(log);
        }
        System.out.println("==============================");
    }

    private void viewAdminStatistics() {
        Map<String, Object> stats = bank.getStatistics();
        System.out.println("\n========== 账户统计 ==========");
        System.out.println("账户总数: " + stats.get("accountCount"));
        System.out.println("总存款金额: " + stats.get("totalBalance") + " 元");
        System.out.println("交易总笔数: " + stats.get("transactionCount"));
        System.out.println("================================");
    }

    private void freezeAccount() {
        System.out.print("请输入要操作的账号: ");
        String accountId = scanner.nextLine();
        System.out.print("请选择操作(1.冻结 2.解冻): ");
        String choice = scanner.nextLine();

        boolean freeze = choice.equals("1");
        if (bank.freezeAccount(accountId, freeze)) {
            System.out.println((freeze ? "冻结" : "解冻") + "成功！");
        } else {
            System.out.println("操作失败！");
        }
    }

    private void unlockAccount() {
        System.out.print("请输入要解锁的账号: ");
        String accountId = scanner.nextLine();

        if (bank.unlockAccount(accountId)) {
            System.out.println("解锁成功！");
        } else {
            System.out.println("解锁失败！");
        }
    }
}

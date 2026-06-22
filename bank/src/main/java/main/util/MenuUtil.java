package util;

import model.Account;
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
            System.out.println("2. 用户注册");
            System.out.println("3. 退出系统");
            System.out.println("=====================================");
            System.out.print("请选择: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    login();
                    break;
                case "2":
                    register();
                    break;
                case "3":
                    saveAndExit();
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
            System.out.println("账号或密码错误！");
        }
    }

    private void register() {
        System.out.print("请输入账号: ");
        String accountId = scanner.nextLine();
        if (accountId.isEmpty()) {
            System.out.println("账号不能为空！");
            return;
        }

        System.out.print("请输入密码: ");
        String password = scanner.nextLine();
        if (password.isEmpty()) {
            System.out.println("密码不能为空！");
            return;
        }

        System.out.print("请再次输入密码: ");
        String confirmPassword = scanner.nextLine();
        if (!password.equals(confirmPassword)) {
            System.out.println("两次输入的密码不一致！");
            return;
        }

        System.out.print("请输入姓名: ");
        String name = scanner.nextLine();
        if (name.isEmpty()) {
            System.out.println("姓名不能为空！");
            return;
        }

        if (bank.createAccount(accountId, password, name, 0)) {
            System.out.println("注册成功！请登录。");
        } else {
            System.out.println("注册失败！账号可能已存在。");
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
            System.out.println("6. 修改密码");
            System.out.println("7. 销户");
            System.out.println("8. 退出登录");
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
                    changePassword();
                    break;
                case "7":
                    deleteAccount();
                    return;
                case "8":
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
            System.out.println("1. 查看所有账户");
            System.out.println("2. 查看所有交易记录");
            System.out.println("3. 账户统计");
            System.out.println("4. 修改密码");
            System.out.println("5. 退出登录");
            System.out.println("-------------------------------");
            System.out.print("请选择: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    viewAllAccounts();
                    break;
                case "2":
                    viewAllTransactions();
                    break;
                case "3":
                    viewStatistics();
                    break;
                case "4":
                    changePassword();
                    break;
                case "5":
                    bank.logout();
                    System.out.println("已退出登录");
                    return;
                default:
                    System.out.println("无效选择，请重新输入！");
            }
        }
    }

    private void queryBalance() {
        System.out.println("当前余额: " + bank.getBalance() + " 元");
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
                System.out.println("取款成功！当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("取款失败！余额可能不足或操作无效。");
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
                System.out.println("转账成功！当前余额: " + bank.getBalance() + " 元");
            } else {
                System.out.println("转账失败！可能原因：对方账号不存在、余额不足或不能转给自己。");
            }
        } catch (NumberFormatException e) {
            System.out.println("输入金额格式不正确！");
        }
    }

    private void viewTransactions() {
        List<Transaction> transactions = bank.getTransactionHistory();
        if (transactions.isEmpty()) {
            System.out.println("暂无交易记录！");
            return;
        }
        System.out.println("\n========== 交易明细 ==========");
        for (Transaction tx : transactions) {
            System.out.println(tx);
        }
        System.out.println("==============================");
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
        System.out.printf("%-15s %-10s %-15s\n", "账号", "姓名", "余额");
        System.out.println("--------------------------------");
        for (Account account : accounts) {
            System.out.printf("%-15s %-10s %.2f元\n",
                    account.getAccountId(), account.getName(), account.getBalance());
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

    private void viewStatistics() {
        Map<String, Object> stats = bank.getStatistics();
        System.out.println("\n========== 账户统计 ==========");
        System.out.println("账户总数: " + stats.get("accountCount"));
        System.out.println("总存款金额: " + stats.get("totalBalance") + " 元");
        System.out.println("交易总笔数: " + stats.get("transactionCount"));
        System.out.println("================================");
    }

    private void saveAndExit() {
        DataUtil.saveAccounts(bank.getAccounts());
        System.out.println("数据已保存，感谢使用！");
    }
}

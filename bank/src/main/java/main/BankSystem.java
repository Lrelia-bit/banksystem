package main;

import service.Bank;
import util.DataUtil;
import util.MenuUtil;

public class BankSystem {
    public static void main(String[] args) {
        System.out.println("欢迎使用银行账户管理系统！");

        Bank bank = new Bank();

        java.util.Map<String, model.Account> savedAccounts = DataUtil.loadAccounts();
        if (!savedAccounts.isEmpty()) {
            bank.setAccounts(savedAccounts);
            System.out.println("已加载 " + savedAccounts.size() + " 个账户数据");
        }

        MenuUtil menu = new MenuUtil(bank);
        menu.mainMenu();
    }
}

package main;

import service.Bank;
import util.MenuUtil;

public class BankSystem {
    public static void main(String[] args) {
        System.out.println("欢迎使用银行账户管理系统！");
        System.out.println("正在连接数据库...");

        Bank bank = new Bank();
        MenuUtil menu = new MenuUtil(bank);
        menu.mainMenu();
    }
}

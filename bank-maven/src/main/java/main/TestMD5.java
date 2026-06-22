package main;

import util.MD5Util;

public class TestMD5 {
    public static void main(String[] args) {
        System.out.println("admin123 MD5: " + MD5Util.encrypt("admin123"));
    }
}

package util;

import model.Account;
import model.Transaction;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataUtil {
    private static final String DATA_FILE = "data/accounts.txt";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void saveAccounts(Map<String, Account> accounts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Account account : accounts.values()) {
                writer.write(serializeAccount(account));
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("保存数据失败: " + e.getMessage());
        }
    }

    public static Map<String, Account> loadAccounts() {
        Map<String, Account> accounts = new HashMap<>();
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return accounts;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Account account = deserializeAccount(line);
                if (account != null) {
                    accounts.put(account.getAccountId(), account);
                }
            }
        } catch (IOException e) {
            System.out.println("加载数据失败: " + e.getMessage());
        }
        return accounts;
    }

    private static String serializeAccount(Account account) {
        StringBuilder sb = new StringBuilder();
        sb.append("Account{");
        sb.append("accountId=").append(escape(account.getAccountId())).append(",");
        sb.append("password=").append(escape(account.getPassword())).append(",");
        sb.append("name=").append(escape(account.getName())).append(",");
        sb.append("balance=").append(account.getBalance()).append(",");
        sb.append("isAdmin=").append(account.isAdmin()).append(",");
        sb.append("transactions=[");

        List<Transaction> txs = account.getTransactions();
        for (int i = 0; i < txs.size(); i++) {
            Transaction tx = txs.get(i);
            sb.append("Transaction{");
            sb.append("type=").append(escape(tx.getType())).append(",");
            sb.append("amount=").append(tx.getAmount()).append(",");
            sb.append("time=").append(tx.getTime() != null ? tx.getTime().format(FORMATTER) : "").append(",");
            sb.append("description=").append(escape(tx.getDescription())).append(",");
            sb.append("relatedAccountId=").append(escape(tx.getRelatedAccountId() != null ? tx.getRelatedAccountId() : ""));
            sb.append("}");
            if (i < txs.size() - 1) {
                sb.append(";");
            }
        }

        sb.append("]}");
        return sb.toString();
    }

    private static Account deserializeAccount(String line) {
        try {
            if (!line.startsWith("Account{") || !line.endsWith("}")) {
                return null;
            }

            String content = line.substring(8, line.length() - 1);
            Account account = new Account();
            List<Transaction> transactions = new ArrayList<>();

            int transactionsStart = content.indexOf("transactions=[");
            if (transactionsStart != -1) {
                String mainPart = content.substring(0, transactionsStart);
                String transactionsPart = content.substring(transactionsStart + 14, content.length() - 1);

                parseMainPart(account, mainPart);
                transactions = parseTransactions(transactionsPart);
            } else {
                parseMainPart(account, content);
            }

            account.setTransactions(transactions);
            return account;
        } catch (Exception e) {
            return null;
        }
    }

    private static void parseMainPart(Account account, String part) {
        String[] fields = part.split(",");
        for (String field : fields) {
            if (field.isEmpty()) continue;
            int eqIndex = field.indexOf('=');
            if (eqIndex == -1) continue;

            String key = field.substring(0, eqIndex).trim();
            String value = field.substring(eqIndex + 1).trim();

            switch (key) {
                case "accountId":
                    account.setAccountId(unescape(value));
                    break;
                case "password":
                    account.setPassword(unescape(value));
                    break;
                case "name":
                    account.setName(unescape(value));
                    break;
                case "balance":
                    account.setBalance(Double.parseDouble(value));
                    break;
                case "isAdmin":
                    account.setAdmin(Boolean.parseBoolean(value));
                    break;
            }
        }
    }

    private static List<Transaction> parseTransactions(String part) {
        List<Transaction> transactions = new ArrayList<>();
        if (part.isEmpty()) return transactions;

        String[] txStrings = part.split(";");
        for (String txStr : txStrings) {
            txStr = txStr.trim();
            if (!txStr.startsWith("Transaction{") || !txStr.endsWith("}")) continue;

            String txContent = txStr.substring(12, txStr.length() - 1);
            Transaction tx = new Transaction();

            String[] fields = txContent.split(",");
            for (String field : fields) {
                if (field.isEmpty()) continue;
                int eqIndex = field.indexOf('=');
                if (eqIndex == -1) continue;

                String key = field.substring(0, eqIndex).trim();
                String value = field.substring(eqIndex + 1).trim();

                switch (key) {
                    case "type":
                        tx.setType(unescape(value));
                        break;
                    case "amount":
                        tx.setAmount(Double.parseDouble(value));
                        break;
                    case "time":
                        if (!value.isEmpty()) {
                            tx.setTime(LocalDateTime.parse(value, FORMATTER));
                        }
                        break;
                    case "description":
                        tx.setDescription(unescape(value));
                        break;
                    case "relatedAccountId":
                        tx.setRelatedAccountId(value.isEmpty() ? null : unescape(value));
                        break;
                }
            }
            transactions.add(tx);
        }
        return transactions;
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace(",", "\\,")
                .replace("=", "\\=")
                .replace("[", "\\[")
                .replace("]", "\\]")
                .replace("{", "\\{")
                .replace("}", "\\}")
                .replace(";", "\\;");
    }

    private static String unescape(String s) {
        if (s == null) return "";
        return s.replace("\\=", "=")
                .replace("\\,", ",")
                .replace("\\[", "[")
                .replace("\\]", "]")
                .replace("\\{", "{")
                .replace("\\}", "}")
                .replace("\\;", ";")
                .replace("\\\\", "\\");
    }
}

package util;

import model.Transaction;

import java.io.FileWriter;
import java.io.IOException;
import java.util.List;

public class ExportUtil {

    public static boolean exportTransactionsToCsv(List<Transaction> transactions, String filePath) {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write("\uFEFF");
            writer.write("交易时间,交易类型,金额,手续费,描述,对方账号\n");

            for (Transaction tx : transactions) {
                String line = String.format("%s,%s,%.2f,%.2f,%s,%s\n",
                        tx.getTransactionTime(),
                        tx.getType(),
                        tx.getAmount(),
                        tx.getFee(),
                        tx.getDescription(),
                        tx.getRelatedAccountId() != null ? tx.getRelatedAccountId() : "");
                writer.write(line);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
}

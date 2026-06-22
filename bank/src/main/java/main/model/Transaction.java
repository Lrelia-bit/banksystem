package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Transaction {
    public static final String TYPE_DEPOSIT = "存款";
    public static final String TYPE_WITHDRAW = "取款";
    public static final String TYPE_TRANSFER_IN = "转入";
    public static final String TYPE_TRANSFER_OUT = "转出";

    private String type;
    private double amount;
    private LocalDateTime time;
    private String description;
    private String relatedAccountId;

    public Transaction() {
    }

    public Transaction(String type, double amount, String description) {
        this.type = type;
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.description = description;
    }

    public Transaction(String type, double amount, String description, String relatedAccountId) {
        this.type = type;
        this.amount = amount;
        this.time = LocalDateTime.now();
        this.description = description;
        this.relatedAccountId = relatedAccountId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDateTime getTime() {
        return time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRelatedAccountId() {
        return relatedAccountId;
    }

    public void setRelatedAccountId(String relatedAccountId) {
        this.relatedAccountId = relatedAccountId;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return String.format("%s | %s | %.2f元 | %s",
                time.format(formatter), type, amount, description);
    }
}

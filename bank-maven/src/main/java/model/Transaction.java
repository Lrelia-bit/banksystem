package model;

public class Transaction {
    public static final String TYPE_DEPOSIT = "存款";
    public static final String TYPE_WITHDRAW = "取款";
    public static final String TYPE_TRANSFER_IN = "转入";
    public static final String TYPE_TRANSFER_OUT = "转出";

    private int id;
    private String accountId;
    private String type;
    private double amount;
    private double fee;
    private String description;
    private String relatedAccountId;
    private String transactionTime;

    public Transaction() {
    }

    public Transaction(String accountId, String type, double amount, double fee, String description) {
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.fee = fee;
        this.description = description;
    }

    public Transaction(String accountId, String type, double amount, double fee, String description, String relatedAccountId) {
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.fee = fee;
        this.description = description;
        this.relatedAccountId = relatedAccountId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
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

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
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

    public String getTransactionTime() {
        return transactionTime;
    }

    public void setTransactionTime(String transactionTime) {
        this.transactionTime = transactionTime;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %.2f元 | %s",
                transactionTime, type, amount, description);
    }
}

package model;

public class OperationLog {
    private int id;
    private String accountId;
    private String operation;
    private String details;
    private String ipAddress;
    private String operationTime;

    public OperationLog() {
    }

    public OperationLog(String accountId, String operation, String details) {
        this.accountId = accountId;
        this.operation = operation;
        this.details = details;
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

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getOperationTime() {
        return operationTime;
    }

    public void setOperationTime(String operationTime) {
        this.operationTime = operationTime;
    }

    @Override
    public String toString() {
        return String.format("%s | %s | %s | %s",
                operationTime, accountId, operation, details);
    }
}

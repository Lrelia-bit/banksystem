package model;

public class FixedDeposit {
    private int id;
    private String accountId;
    private double principal;
    private double rate;
    private int term;
    private double interest;
    private double maturityAmount;
    private String startDate;
    private String endDate;
    private String status;
    private String createTime;

    public FixedDeposit() {
        this.status = "存期中";
    }

    public FixedDeposit(String accountId, double principal, double rate, int term) {
        this();
        this.accountId = accountId;
        this.principal = principal;
        this.rate = rate;
        this.term = term;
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

    public double getPrincipal() {
        return principal;
    }

    public void setPrincipal(double principal) {
        this.principal = principal;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public int getTerm() {
        return term;
    }

    public void setTerm(int term) {
        this.term = term;
    }

    public double getInterest() {
        return interest;
    }

    public void setInterest(double interest) {
        this.interest = interest;
    }

    public double getMaturityAmount() {
        return maturityAmount;
    }

    public void setMaturityAmount(double maturityAmount) {
        this.maturityAmount = maturityAmount;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return String.format("定期%d月 | 本金:%.2f元 | 利率:%.2f%% | 到期本息:%.2f元 | 状态:%s",
                term, principal, rate * 100, maturityAmount, status);
    }
}

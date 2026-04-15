package model;

import java.sql.Date;

public class Claim {
    private int claimId;
    private int userId;
    private int policyId;
    private double amount;
    private Date claimDate;
    private String status;

    public Claim() {}

    public Claim(int claimId, int userId, int policyId, double amount, Date claimDate, String status) {
        this.claimId = claimId;
        this.userId = userId;
        this.policyId = policyId;
        this.amount = amount;
        this.claimDate = claimDate;
        this.status = status;
    }

    public int getClaimId() { return claimId; }
    public void setClaimId(int claimId) { this.claimId = claimId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public int getPolicyId() { return policyId; }
    public void setPolicyId(int policyId) { this.policyId = policyId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Date getClaimDate() { return claimDate; }
    public void setClaimDate(Date claimDate) { this.claimDate = claimDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Claim ID: " + claimId + " | Policy ID: " + policyId + " | Amount: $" + amount + " | Date: " + claimDate + " | Status: " + status;
    }
}

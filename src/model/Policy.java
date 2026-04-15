package model;

public class Policy {
    private int policyId;
    private int userId;
    private String policyName;
    private double coverageAmount;
    private double premiumAmount;

    public Policy() {}

    public Policy(int policyId, int userId, String policyName, double coverageAmount, double premiumAmount) {
        this.policyId = policyId;
        this.userId = userId;
        this.policyName = policyName;
        this.coverageAmount = coverageAmount;
        this.premiumAmount = premiumAmount;
    }

    public int getPolicyId() { return policyId; }
    public void setPolicyId(int policyId) { this.policyId = policyId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getPolicyName() { return policyName; }
    public void setPolicyName(String policyName) { this.policyName = policyName; }
    public double getCoverageAmount() { return coverageAmount; }
    public void setCoverageAmount(double coverageAmount) { this.coverageAmount = coverageAmount; }
    public double getPremiumAmount() { return premiumAmount; }
    public void setPremiumAmount(double premiumAmount) { this.premiumAmount = premiumAmount; }

    @Override
    public String toString() {
        return "Policy ID: " + policyId + " | Name: " + policyName + " | Coverage: $" + coverageAmount + " | Premium: $" + premiumAmount;
    }
}

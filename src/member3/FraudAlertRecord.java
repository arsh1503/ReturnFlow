package member3;


public class FraudAlertRecord {

    private int alertId;
    private int customerId;
    private String customerName;
    private int returnId;
    private String ruleType;        
    private String alertDate;
    private String alertStatus;     
    private String adminRemarks;

    public FraudAlertRecord(int alertId, int customerId, String customerName, int returnId,
                            String ruleType, String alertDate, String alertStatus,
                            String adminRemarks) {
        this.alertId = alertId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.returnId = returnId;
        this.ruleType = ruleType;
        this.alertDate = alertDate;
        this.alertStatus = alertStatus;
        this.adminRemarks = adminRemarks;
    }

   
    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(alertStatus);
    }

    
    public boolean isCleared() {
        return "APPROVED".equalsIgnoreCase(alertStatus);
    }

    // REJECTED = admin confirmed the fraud
    public boolean isConfirmed() {
        return "REJECTED".equalsIgnoreCase(alertStatus);
    }

    public int getAlertId() { return alertId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public int getReturnId() { return returnId; }
    public String getRuleType() { return ruleType; }
    public String getAlertDate() { return alertDate; }
    public String getAlertStatus() { return alertStatus; }
    public String getAdminRemarks() { return adminRemarks; }
}

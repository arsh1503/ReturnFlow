package member3;

import java.time.LocalDate;

/** Read-only view of one row of the fraud_alerts table (with customer name). */
public class FraudAlertRecord {

    private final int alertId;
    private final int customerId;
    private final String customerName;
    private final int returnId;
    private final String ruleType;
    private final LocalDate alertDate;
    private final String alertStatus;   // PENDING / APPROVED / REJECTED
    private final String adminRemarks;

    public FraudAlertRecord(int alertId, int customerId, String customerName, int returnId,
                            String ruleType, LocalDate alertDate, String alertStatus,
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

    // Admin panel (member1): APPROVED = alert cleared, return goes back to PENDING.
    //                        REJECTED = fraud confirmed, return is rejected.
    public boolean isPending()   { return "PENDING".equalsIgnoreCase(alertStatus); }
    public boolean isCleared()   { return "APPROVED".equalsIgnoreCase(alertStatus); }
    public boolean isConfirmed() { return "REJECTED".equalsIgnoreCase(alertStatus); }

    public int getAlertId() { return alertId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public int getReturnId() { return returnId; }
    public String getRuleType() { return ruleType; }
    public LocalDate getAlertDate() { return alertDate; }
    public String getAlertStatus() { return alertStatus; }
    public String getAdminRemarks() { return adminRemarks; }
}

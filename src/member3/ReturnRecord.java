package member3;

import java.time.LocalDate;
import java.util.Set;

/**
 * One fully-joined view of a return: request + customer + product +
 * inspection + refund + replacement. Built by ReturnRecordDAO and used by
 * the tracker, the analytics (Streams) and the audit report.
 */
public class ReturnRecord {

    // Refund statuses that mean "money has NOT been paid out".
    // Anything else (COMPLETED, PROCESSED, PAID ...) counts as paid.
    // If your teammate uses a different "failed" word, add it here.
    private static final Set<String> NOT_PAID_STATUSES =
            Set.of("PENDING", "FAILED", "CANCELLED", "REJECTED");

    private final int returnId;
    private final int orderItemId;
    private final int customerId;
    private final String customerName;
    private final String productName;
    private final int quantityRequested;
    private final double unitPrice;
    private final String reason;
    private final LocalDate requestDate;
    private final String status;
    private final String rejectionReason;

    // Inspection (null when not inspected yet)
    private String inspectionCondition;
    private String inspectionResult;
    private String inspectionRemarks;
    private LocalDate inspectionDate;

    // Refund (null when no refund row exists)
    private Double refundAmount;
    private String refundStatus;
    private LocalDate refundDate;

    // Replacement (null when no replacement row exists)
    private String replacementProduct;
    private String replacementStatus;
    private LocalDate replacementDate;

    private int fraudAlertCount;
    private int pendingAlertCount;

    public ReturnRecord(int returnId, int orderItemId, int customerId, String customerName,
                        String productName, int quantityRequested, double unitPrice,
                        String reason, LocalDate requestDate, String status,
                        String rejectionReason) {
        this.returnId = returnId;
        this.orderItemId = orderItemId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.productName = productName;
        this.quantityRequested = quantityRequested;
        this.unitPrice = unitPrice;
        this.reason = reason;
        this.requestDate = requestDate;
        this.status = status;
        this.rejectionReason = rejectionReason;
    }

    // ---------- setters for the optional (LEFT JOIN) parts ----------

    public void setInspection(String condition, String result, String remarks, LocalDate date) {
        this.inspectionCondition = condition;
        this.inspectionResult = result;
        this.inspectionRemarks = remarks;
        this.inspectionDate = date;
    }

    public void setRefund(Double amount, String status, LocalDate date) {
        this.refundAmount = amount;
        this.refundStatus = status;
        this.refundDate = date;
    }

    public void setReplacement(String product, String status, LocalDate date) {
        this.replacementProduct = product;
        this.replacementStatus = status;
        this.replacementDate = date;
    }

    public void setFraudAlerts(int total, int pending) {
        this.fraudAlertCount = total;
        this.pendingAlertCount = pending;
    }

    // ---------- derived helpers (used inside stream lambdas) ----------

    /** Original value of the items being returned. */
    public double getGrossValue() {
        return quantityRequested * unitPrice;
    }

    public boolean isInspected() {
        return inspectionCondition != null;
    }

    public boolean hasRefund() {
        return refundAmount != null;
    }

    public boolean hasReplacement() {
        return replacementProduct != null;
    }

    public boolean isRejected() {
        return "REJECTED".equalsIgnoreCase(status);
    }

    /** A return is "processed" once it has moved past the initial PENDING state. */
    public boolean isProcessed() {
        return !"PENDING".equalsIgnoreCase(status);
    }

    /** True when a refund exists and its money has actually been paid out. */
    public boolean isRefundPaid() {
        return hasRefund() && refundStatus != null
                && !NOT_PAID_STATUSES.contains(refundStatus.toUpperCase());
    }

    /** Amount withheld from the customer = original value - refund paid (never negative). */
    public double getDeduction() {
        return isRefundPaid() ? Math.max(0, getGrossValue() - refundAmount) : 0;
    }

    public boolean isReplacementDone() {
        return hasReplacement() && replacementStatus != null
                && !NOT_PAID_STATUSES.contains(replacementStatus.toUpperCase());
    }

    // ---------- getters ----------

    public int getReturnId() { return returnId; }
    public int getOrderItemId() { return orderItemId; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public String getProductName() { return productName; }
    public int getQuantityRequested() { return quantityRequested; }
    public double getUnitPrice() { return unitPrice; }
    public String getReason() { return reason; }
    public LocalDate getRequestDate() { return requestDate; }
    public String getStatus() { return status; }
    public String getRejectionReason() { return rejectionReason; }
    public String getInspectionCondition() { return inspectionCondition; }
    public String getInspectionResult() { return inspectionResult; }
    public String getInspectionRemarks() { return inspectionRemarks; }
    public LocalDate getInspectionDate() { return inspectionDate; }
    public Double getRefundAmount() { return refundAmount; }
    public String getRefundStatus() { return refundStatus; }
    public LocalDate getRefundDate() { return refundDate; }
    public String getReplacementProduct() { return replacementProduct; }
    public String getReplacementStatus() { return replacementStatus; }
    public LocalDate getReplacementDate() { return replacementDate; }
    public int getFraudAlertCount() { return fraudAlertCount; }
    public int getPendingAlertCount() { return pendingAlertCount; }
}

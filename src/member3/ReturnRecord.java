package member3;


public class ReturnRecord {

   
    private int returnId;
    private int customerId;
    private String customerName;
    private String productName;
    private int quantity;
    private double unitPrice;
    private String reason;
    private String requestDate;
    private String status;           
    private String rejectionReason;
    private String inspectionCondition;  

    private String resolutionType;    
    private double refundAmount;
    private double deductionAmount;
    private String processedDate;

  
    private int alertCount;
    private int pendingAlertCount;

    
   
    public double getGrossValue() {
        return quantity * unitPrice;
    }

    public boolean isRejected() {
        return "REJECTED".equalsIgnoreCase(status);
    }

  
    public boolean isProcessed() {
        return !"PENDING".equalsIgnoreCase(status);
    }

    public boolean isInspected() {
        return inspectionCondition != null;
    }

    public boolean hasRefund() {
        return "REFUND".equalsIgnoreCase(resolutionType);
    }

    public boolean hasReplacement() {
        return "REPLACEMENT".equalsIgnoreCase(resolutionType);
    }

    
    public boolean isRefundPaid() {
        return hasRefund() && "COMPLETED".equalsIgnoreCase(status);
    }

    public boolean isReplacementDone() {
        return hasReplacement() && "COMPLETED".equalsIgnoreCase(status);
    }

 
    public double getDeduction() {
        if (isRefundPaid()) {
            return deductionAmount;
        }
        return 0;
    }

    
    public int getReturnId() { return returnId; }
    public void setReturnId(int returnId) { this.returnId = returnId; }

    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public String getInspectionCondition() { return inspectionCondition; }
    public void setInspectionCondition(String inspectionCondition) { this.inspectionCondition = inspectionCondition; }

    public String getResolutionType() { return resolutionType; }
    public void setResolutionType(String resolutionType) { this.resolutionType = resolutionType; }

    public double getRefundAmount() { return refundAmount; }
    public void setRefundAmount(double refundAmount) { this.refundAmount = refundAmount; }

    public double getDeductionAmount() { return deductionAmount; }
    public void setDeductionAmount(double deductionAmount) { this.deductionAmount = deductionAmount; }

    public String getProcessedDate() { return processedDate; }
    public void setProcessedDate(String processedDate) { this.processedDate = processedDate; }

    public int getAlertCount() { return alertCount; }
    public void setAlertCount(int alertCount) { this.alertCount = alertCount; }

    public int getPendingAlertCount() { return pendingAlertCount; }
    public void setPendingAlertCount(int pendingAlertCount) { this.pendingAlertCount = pendingAlertCount; }
}

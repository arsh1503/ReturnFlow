package member1;

public class ReturnRequest {

    private int returnId;
    private int orderItemId;
    private int quantityRequested;
    private String reason;
    private String requestDate;
    private String status;
    private String rejectionReason;

    public ReturnRequest(int orderItemId, int quantityRequested, String reason) {

        this.orderItemId = orderItemId;
        this.quantityRequested = quantityRequested;
        this.reason = reason;
        this.status = "PENDING";
    }

    public int getReturnId() {
        return returnId;
    }

    public void setReturnId(int returnId) {
        this.returnId = returnId;
    }

    public int getOrderItemId() {
        return orderItemId;
    }

    public int getQuantityRequested() {
        return quantityRequested;
    }

    public String getReason() {
        return reason;
    }

    public String getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(String requestDate) {
        this.requestDate = requestDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}

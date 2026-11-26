package member3;

import java.util.List;

/**
 * Feature 1 - Customer Return Tracker.
 * Turns a ReturnRecord into a live progress timeline:
 * Request -> Eligibility -> Inspection -> Refund/Replacement -> Closed.
 */
public class ReturnTracker {

    private static final int TOTAL_STAGES = 5;

    private int doneStages;   // reset for every timeline

    /** Full timeline for one return. */
    public void showTimeline(ReturnRecord r) {

        doneStages = 0;

        System.out.println();
        System.out.println(Fmt.line('=', 66));
        System.out.println(" RETURN TRACKER  -  Return ID " + r.getReturnId());
        System.out.println(Fmt.line('=', 66));
        System.out.println(" Customer : " + r.getCustomerName() + " (ID " + r.getCustomerId() + ")");
        System.out.println(" Product  : " + r.getProductName() + "  x " + r.getQuantityRequested()
                + "   [" + Fmt.money(r.getGrossValue()) + "]");
        System.out.println(" Status   : " + r.getStatus());
        System.out.println(Fmt.line('-', 66));

        boolean rejected = r.isRejected();

        // Stage 1 - request is always done (the row exists)
        stage("DONE", "1. Request submitted",
                Fmt.date(r.getRequestDate()) + " | Reason: " + Fmt.orDash(r.getReason()));

        // Stage 2 - eligibility + fraud screening
        if (rejected) {
            stage("STOP", "2. Eligibility / review", "Rejected - " + Fmt.orDash(r.getRejectionReason()));
        } else if (r.getPendingAlertCount() > 0) {
            stage("WAIT", "2. Eligibility / review",
                    "Held for fraud review (" + r.getPendingAlertCount() + " open alert)");
        } else {
            String note = r.getFraudAlertCount() > 0 ? "Accepted (fraud alert reviewed & cleared)"
                                                     : "Accepted";
            stage("DONE", "2. Eligibility / review", note);
        }

        // Stage 3 - inspection
        if (rejected) {
            stage("SKIP", "3. Product inspection", "Not applicable");
        } else if (r.isInspected()) {
            stage("DONE", "3. Product inspection",
                    Fmt.date(r.getInspectionDate()) + " | Condition: " + r.getInspectionCondition()
                    + " | Result: " + Fmt.orDash(r.getInspectionResult()));
            if (r.getInspectionRemarks() != null && !r.getInspectionRemarks().isBlank()) {
                System.out.println("                          Remarks: " + r.getInspectionRemarks());
            }
        } else {
            stage("WAIT", "3. Product inspection", "Awaiting inspection");
        }

        // Stage 4 - refund / replacement
        if (rejected) {
            stage("SKIP", "4. Refund / replacement", "Not applicable");
        } else if (r.hasRefund()) {
            stage(r.isRefundPaid() ? "DONE" : "WAIT", "4. Refund",
                    Fmt.money(r.getRefundAmount()) + " | " + r.getRefundStatus()
                    + " | " + Fmt.date(r.getRefundDate()));
            if (r.getDeduction() > 0) {
                System.out.println("                          Deduction applied: " + Fmt.money(r.getDeduction()));
            }
        } else if (r.hasReplacement()) {
            stage(r.isReplacementDone() ? "DONE" : "WAIT", "4. Replacement",
                    r.getReplacementProduct() + " | " + r.getReplacementStatus()
                    + " | " + Fmt.date(r.getReplacementDate()));
        } else {
            stage("WAIT", "4. Refund / replacement", "Awaiting decision");
        }

        // Stage 5 - closed
        if (rejected) {
            stage("STOP", "5. Case closed", "Closed - request rejected");
        } else if (r.isRefundPaid() || r.isReplacementDone()) {
            stage("DONE", "5. Case closed", "Completed");
        } else {
            stage("WAIT", "5. Case closed", "Open");
        }

        System.out.println(Fmt.line('-', 66));
        System.out.println(" Progress : " + progressBar(rejected));
        System.out.println(Fmt.line('=', 66));
    }

    /** One-line-per-return table, used when a Customer ID is searched. */
    public void showCustomerSummary(List<ReturnRecord> records) {

        System.out.println();
        System.out.println(Fmt.line('=', 78));
        System.out.println(" RETURNS FOR " + records.get(0).getCustomerName()
                + " (Customer ID " + records.get(0).getCustomerId() + ")");
        System.out.println(Fmt.line('=', 78));
        System.out.printf(" %-6s %-22s %-4s %-12s %-12s %s%n",
                "RetID", "Product", "Qty", "Requested", "Status", "Stage");
        System.out.println(Fmt.line('-', 78));

        records.forEach(r -> System.out.printf(" %-6d %-22s %-4d %-12s %-12s %s%n",
                r.getReturnId(), Fmt.cut(r.getProductName(), 22), r.getQuantityRequested(),
                Fmt.date(r.getRequestDate()), r.getStatus(), currentStage(r)));

        System.out.println(Fmt.line('=', 78));
    }

    /** Short text describing where a return currently is (no printing). */
    public String currentStage(ReturnRecord r) {

        if (r.isRejected())                        return "Closed (rejected)";
        if (r.isRefundPaid() || r.isReplacementDone()) return "Completed";
        if (r.getPendingAlertCount() > 0)          return "Fraud review";
        if (r.hasRefund() || r.hasReplacement())   return "Resolution in progress";
        if (r.isInspected())                       return "Inspected";
        return "Awaiting inspection";
    }

    // ------------------------------------------------------------------

    private void stage(String state, String name, String detail) {
        if (state.equals("DONE")) {
            doneStages++;
        }
        System.out.printf(" [%-4s] %-24s %s%n", state, name, detail);
    }

    private String progressBar(boolean rejected) {

        if (rejected) {
            return "[##########] CLOSED - REJECTED";
        }

        int percent = doneStages * 100 / TOTAL_STAGES;
        int filled = percent / 10;

        return "[" + "#".repeat(filled) + "-".repeat(10 - filled) + "] " + percent + "% complete";
    }
}

package member3;

import java.util.ArrayList;
import java.util.List;


public class AnalyticsSummary {

   
    long totalRequests;
    long totalCustomers;
    long processedReturns;    
    long pendingReturns;
    long approvedReturns;
    long inspectedReturns;
    long completedReturns;
    long rejectedReturns;
    double rejectedValue;     

   
    long refundsPaidCount;
    double totalRefundPaid;
    double totalDeductionsSaved;
    long replacementsCompleted;

    long intactCount;
    long damagedCount;
    long wrongItemCount;

    long totalFraudAlerts;
    long pendingAlerts;
    long clearedAlerts;
    long confirmedAlerts;
    long flaggedReturns;
    long flaggedCustomers;

    public long getTotalReturnsProcessed()  { return processedReturns; }
    public double getTotalRefundPaid()      { return totalRefundPaid; }
    public double getTotalDeductionsSaved() { return totalDeductionsSaved; }
    public long getFraudCount()             { return totalFraudAlerts; }

   
    public List<String> summaryLines() {

        List<String> out = new ArrayList<>();

        out.add("HEADLINE FIGURES");
        out.add(row("Total returns processed", "" + processedReturns));
        out.add(row("Total refund money paid out", money(totalRefundPaid)));
        out.add(row("Deductions saved", money(totalDeductionsSaved)));
        out.add(row("Fraud alerts raised", "" + totalFraudAlerts));
        out.add("");

        out.add("RETURN REQUESTS");
        out.add(row("Total return requests", totalRequests + "  (from " + totalCustomers + " customers)"));
        out.add(row("  - Pending", "" + pendingReturns));
        out.add(row("  - Approved (waiting for inspection)", "" + approvedReturns));
        out.add(row("  - Inspected (waiting for refund)", "" + inspectedReturns));
        out.add(row("  - Completed", "" + completedReturns));
        out.add(row("  - Rejected", rejectedReturns + "  (worth " + money(rejectedValue) + ")"));
        out.add("");

        out.add("REFUNDS & REPLACEMENTS");
        out.add(row("Refunds paid", refundsPaidCount + "  (" + money(totalRefundPaid) + ")"));
        out.add(row("Deductions saved", money(totalDeductionsSaved)));
        out.add(row("Replacements completed", "" + replacementsCompleted));
        out.add("");

        out.add("INSPECTION RESULTS");
        out.add(row("  - Intact", "" + intactCount));
        out.add(row("  - Damaged", "" + damagedCount));
        out.add(row("  - Wrong item", "" + wrongItemCount));
        out.add("");

        out.add("FRAUD MONITORING");
        out.add(row("Total fraud alerts", "" + totalFraudAlerts));
        out.add(row("  - Pending review", "" + pendingAlerts));
        out.add(row("  - Cleared by admin", "" + clearedAlerts));
        out.add(row("  - Confirmed fraud", "" + confirmedAlerts));
        out.add(row("Returns flagged", "" + flaggedReturns));
        out.add(row("Customers flagged", "" + flaggedCustomers));

        return out;
    }

    // 55000 becomes "Rs. 55,000.00"
    private String money(double amount) {
        return String.format("Rs. %,.2f", amount);
    }

    // one line like   "  Total returns processed      : 6"
    private String row(String label, String value) {
        return String.format("  %-38s : %s", label, value);
    }
}

package member3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Result object produced by AnalyticsService (plain data holder).
 * summaryLines() renders it as text so the dashboard and the audit report
 * always show exactly the same numbers.
 */
public class AnalyticsSummary {

    // ---- returns ----
    long totalRequests;
    long totalCustomers;
    long processedReturns;
    long pendingReturns;
    long rejectedReturns;
    double rejectedValue;
    Map<String, Long> statusBreakdown;

    // ---- money ----
    long refundsPaidCount;
    double totalRefundPaid;
    long refundsPendingCount;
    double totalRefundPending;
    double totalDeductionsSaved;
    long replacementsCompleted;

    // ---- fraud ----
    long totalFraudAlerts;
    long pendingAlerts;
    long clearedAlerts;
    long confirmedAlerts;
    long flaggedReturns;
    long flaggedCustomers;
    Map<String, Long> alertsByRule;

    // ---- insights ----
    Map<String, Integer> topReturnedProducts;
    Map<String, Long> conditionBreakdown;

    // getters for the four headline numbers the project asks for
    public long getTotalReturnsProcessed() { return processedReturns; }
    public double getTotalRefundPaid()     { return totalRefundPaid; }
    public double getTotalDeductionsSaved() { return totalDeductionsSaved; }
    public long getFraudCount()            { return totalFraudAlerts; }

    /** The dashboard text (also reused inside the audit report). */
    public List<String> summaryLines() {

        List<String> out = new ArrayList<>();

        out.add("HEADLINE FIGURES");
        out.add(row("Total returns processed", String.valueOf(processedReturns)));
        out.add(row("Total refund money paid out", Fmt.money(totalRefundPaid)));
        out.add(row("Deductions saved", Fmt.money(totalDeductionsSaved)));
        out.add(row("Fraud alerts raised", String.valueOf(totalFraudAlerts)));
        out.add("");

        out.add("RETURN REQUESTS");
        out.add(row("Total return requests", totalRequests + "  (from " + totalCustomers + " customers)"));
        out.add(row("Processed (decision made)", String.valueOf(processedReturns)));
        out.add(row("Still pending", String.valueOf(pendingReturns)));
        out.add(row("Rejected", rejectedReturns + "  (worth " + Fmt.money(rejectedValue) + ")"));
        statusBreakdown.forEach((status, n) -> out.add(row("  - " + status, String.valueOf(n))));
        out.add("");

        out.add("REFUNDS & REPLACEMENTS");
        out.add(row("Refunds paid", refundsPaidCount + "  (" + Fmt.money(totalRefundPaid) + ")"));
        out.add(row("Refunds still pending", refundsPendingCount + "  (" + Fmt.money(totalRefundPending) + ")"));
        out.add(row("Deductions saved", Fmt.money(totalDeductionsSaved)));
        out.add(row("Replacements completed", String.valueOf(replacementsCompleted)));
        out.add("");

        out.add("FRAUD MONITORING");
        out.add(row("Total fraud alerts", String.valueOf(totalFraudAlerts)));
        out.add(row("  - Pending review", String.valueOf(pendingAlerts)));
        out.add(row("  - Cleared by admin", String.valueOf(clearedAlerts)));
        out.add(row("  - Confirmed (return rejected)", String.valueOf(confirmedAlerts)));
        out.add(row("Returns flagged", String.valueOf(flaggedReturns)));
        out.add(row("Customers flagged", String.valueOf(flaggedCustomers)));
        alertsByRule.forEach((rule, n) -> out.add(row("  - " + rule, String.valueOf(n))));
        out.add("");

        out.add("INSIGHTS");
        if (topReturnedProducts.isEmpty()) {
            out.add(row("Most returned products", "-"));
        } else {
            out.add("  Most returned products (units):");
            topReturnedProducts.forEach((p, units) -> out.add(row("  - " + p, String.valueOf(units))));
        }
        if (conditionBreakdown.isEmpty()) {
            out.add(row("Inspection conditions", "no inspections yet"));
        } else {
            out.add("  Inspection conditions:");
            conditionBreakdown.forEach((c, n) -> out.add(row("  - " + c, String.valueOf(n))));
        }

        return out;
    }

    private static String row(String label, String value) {
        return String.format("  %-34s : %s", label, value);
    }
}

package member3;

import java.util.List;


public class AnalyticsService {

    public AnalyticsSummary analyze(List<ReturnRecord> returns, List<FraudAlertRecord> alerts) {

        AnalyticsSummary s = new AnalyticsSummary();

        
        s.totalRequests = returns.size();

        s.totalCustomers = returns.stream()
                .map(r -> r.getCustomerId())
                .distinct()
                .count();

        s.processedReturns = returns.stream().filter(r -> r.isProcessed()).count();

        s.pendingReturns   = returns.stream().filter(r -> r.getStatus().equals("PENDING")).count();
        s.approvedReturns  = returns.stream().filter(r -> r.getStatus().equals("APPROVED")).count();
        s.inspectedReturns = returns.stream().filter(r -> r.getStatus().equals("INSPECTED")).count();
        s.completedReturns = returns.stream().filter(r -> r.getStatus().equals("COMPLETED")).count();
        s.rejectedReturns  = returns.stream().filter(r -> r.isRejected()).count();

        // value of all rejected items: keep rejected, take their value, add up
        s.rejectedValue = returns.stream()
                .filter(r -> r.isRejected())
                .mapToDouble(r -> r.getGrossValue())
                .sum();

        // ---------------- money ----------------
        s.refundsPaidCount = returns.stream().filter(r -> r.isRefundPaid()).count();

        s.totalRefundPaid = returns.stream()
                .filter(r -> r.isRefundPaid())
                .mapToDouble(r -> r.getRefundAmount())
                .sum();

        // getDeduction() already gives 0 for returns that were not refunded
        s.totalDeductionsSaved = returns.stream()
                .mapToDouble(r -> r.getDeduction())
                .sum();

        s.replacementsCompleted = returns.stream().filter(r -> r.isReplacementDone()).count();

        // ---------------- inspection results ----------------
        s.intactCount    = returns.stream().filter(r -> "INTACT".equals(r.getInspectionCondition())).count();
        s.damagedCount   = returns.stream().filter(r -> "DAMAGED".equals(r.getInspectionCondition())).count();
        s.wrongItemCount = returns.stream().filter(r -> "WRONG_ITEM".equals(r.getInspectionCondition())).count();

        // ---------------- fraud ----------------
        s.totalFraudAlerts = alerts.size();
        s.pendingAlerts    = alerts.stream().filter(a -> a.isPending()).count();
        s.clearedAlerts    = alerts.stream().filter(a -> a.isCleared()).count();
        s.confirmedAlerts  = alerts.stream().filter(a -> a.isConfirmed()).count();

        s.flaggedReturns = alerts.stream().map(a -> a.getReturnId()).distinct().count();
        s.flaggedCustomers = alerts.stream().map(a -> a.getCustomerId()).distinct().count();

        return s;
    }
}

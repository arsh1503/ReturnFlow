package member3;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Feature 2 - Admin Analytics.
 * All figures are computed with Java Streams (filter / map / mapToDouble /
 * groupingBy / sorted / limit / distinct) over records loaded from the database.
 */
public class AnalyticsService {

    private static final int TOP_PRODUCTS = 3;

    public AnalyticsSummary analyze(List<ReturnRecord> returns, List<FraudAlertRecord> alerts) {

        AnalyticsSummary s = new AnalyticsSummary();

        // ---------- returns ----------
        s.totalRequests = returns.size();

        s.totalCustomers = returns.stream()
                .map(ReturnRecord::getCustomerId)
                .distinct()
                .count();

        s.processedReturns = returns.stream().filter(ReturnRecord::isProcessed).count();
        s.pendingReturns = s.totalRequests - s.processedReturns;

        s.rejectedReturns = returns.stream().filter(ReturnRecord::isRejected).count();

        s.rejectedValue = returns.stream()
                .filter(ReturnRecord::isRejected)
                .mapToDouble(ReturnRecord::getGrossValue)
                .sum();

        s.statusBreakdown = countBy(returns, r -> r.getStatus().toUpperCase());

        // ---------- money ----------
        s.refundsPaidCount = returns.stream().filter(ReturnRecord::isRefundPaid).count();

        s.totalRefundPaid = returns.stream()
                .filter(ReturnRecord::isRefundPaid)
                .mapToDouble(ReturnRecord::getRefundAmount)
                .sum();

        s.refundsPendingCount = returns.stream()
                .filter(r -> r.hasRefund() && !r.isRefundPaid())
                .count();

        s.totalRefundPending = returns.stream()
                .filter(r -> r.hasRefund() && !r.isRefundPaid())
                .mapToDouble(ReturnRecord::getRefundAmount)
                .sum();

        s.totalDeductionsSaved = returns.stream()
                .mapToDouble(ReturnRecord::getDeduction)
                .sum();

        s.replacementsCompleted = returns.stream().filter(ReturnRecord::isReplacementDone).count();

        // ---------- fraud ----------
        s.totalFraudAlerts = alerts.size();
        s.pendingAlerts = alerts.stream().filter(FraudAlertRecord::isPending).count();
        s.clearedAlerts = alerts.stream().filter(FraudAlertRecord::isCleared).count();
        s.confirmedAlerts = alerts.stream().filter(FraudAlertRecord::isConfirmed).count();

        s.flaggedReturns = alerts.stream().map(FraudAlertRecord::getReturnId).distinct().count();
        s.flaggedCustomers = alerts.stream().map(FraudAlertRecord::getCustomerId).distinct().count();
        s.alertsByRule = countBy(alerts, FraudAlertRecord::getRuleType);

        // ---------- insights ----------
        // units returned per product -> sorted high to low -> top N
        Map<String, Integer> unitsPerProduct = returns.stream()
                .collect(Collectors.groupingBy(
                        ReturnRecord::getProductName,
                        Collectors.summingInt(ReturnRecord::getQuantityRequested)));

        s.topReturnedProducts = unitsPerProduct.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .limit(TOP_PRODUCTS)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new));      // LinkedHashMap keeps the sorted order

        s.conditionBreakdown = returns.stream()
                .filter(ReturnRecord::isInspected)
                .collect(Collectors.groupingBy(
                        ReturnRecord::getInspectionCondition,
                        TreeMap::new,
                        Collectors.counting()));

        return s;
    }

    /**
     * Generic helper (Syllabus: Generics + functional interfaces):
     * counts how many items fall under each key, with keys in sorted order.
     */
    private static <T, K extends Comparable<K>> Map<K, Long> countBy(
            Collection<T> items, Function<T, K> keyExtractor) {

        return items.stream()
                .collect(Collectors.groupingBy(keyExtractor, TreeMap::new, Collectors.counting()));
    }
}

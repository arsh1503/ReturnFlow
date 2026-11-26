package member3;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import shared.DatabaseConnection;

/**
 * Read-only JDBC access for Member 3's features. Never modifies data.
 * Uses PreparedStatement + ResultSet + try-with-resources.
 */
public class ReturnRecordDAO {

    // One query joins every table that describes the life of a return.
    private static final String BASE_QUERY =
            "SELECT rr.return_id, rr.order_item_id, c.customer_id, c.name AS customer_name, " +
            "       p.product_name, rr.quantity_requested, oi.unit_price, rr.reason, " +
            "       rr.request_date, rr.status, rr.rejection_reason, " +
            "       i.product_condition, i.inspection_result, i.remarks, i.inspection_date, " +
            "       rf.refund_amount, rf.refund_status, rf.refund_date, " +
            "       rp.product_name AS replacement_product, rep.replacement_status, " +
            "       rep.replacement_date, " +
            "       (SELECT COUNT(*) FROM fraud_alerts fa WHERE fa.return_id = rr.return_id) " +
            "           AS alert_count, " +
            "       (SELECT COUNT(*) FROM fraud_alerts fa WHERE fa.return_id = rr.return_id " +
            "           AND fa.alert_status = 'PENDING') AS pending_alert_count " +
            "FROM return_requests rr " +
            "JOIN order_items oi ON rr.order_item_id = oi.order_item_id " +
            "JOIN orders o ON oi.order_id = o.order_id " +
            "JOIN customers c ON o.customer_id = c.customer_id " +
            "JOIN products p ON oi.product_id = p.product_id " +
            "LEFT JOIN inspections i ON i.return_id = rr.return_id " +
            "LEFT JOIN refunds rf ON rf.return_id = rr.return_id " +
            "LEFT JOIN replacements rep ON rep.return_id = rr.return_id " +
            "LEFT JOIN products rp ON rep.replacement_product_id = rp.product_id ";

    private static final String ORDER_BY = " ORDER BY rr.return_id";

    /** All returns in the system (used by analytics + audit report). */
    public List<ReturnRecord> findAll() throws SQLException {
        return runQuery(BASE_QUERY + ORDER_BY, null);
    }

    /** The return with this ID. */
    public ReturnRecord findByReturnId(int returnId)
            throws SQLException, RecordNotFoundException {

        List<ReturnRecord> list = runQuery(BASE_QUERY + "WHERE rr.return_id = ?" + ORDER_BY, returnId);

        if (list.isEmpty()) {
            throw new RecordNotFoundException("No return found with Return ID " + returnId + ".");
        }
        return list.get(0);
    }

    /** Every return raised by one customer. */
    public List<ReturnRecord> findByCustomerId(int customerId)
            throws SQLException, RecordNotFoundException {

        if (!customerExists(customerId)) {
            throw new RecordNotFoundException("No customer found with Customer ID " + customerId + ".");
        }
        return runQuery(BASE_QUERY + "WHERE c.customer_id = ?" + ORDER_BY, customerId);
    }

    /** All fraud alerts (used by analytics + audit report). */
    public List<FraudAlertRecord> findAllFraudAlerts() throws SQLException {

        String sql = "SELECT fa.alert_id, fa.customer_id, c.name, fa.return_id, fa.rule_type, " +
                     "       fa.alert_date, fa.alert_status, fa.admin_remarks " +
                     "FROM fraud_alerts fa " +
                     "JOIN customers c ON fa.customer_id = c.customer_id " +
                     "ORDER BY fa.alert_id";

        List<FraudAlertRecord> alerts = new ArrayList<>();

        try (Connection con = open();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                alerts.add(new FraudAlertRecord(
                        rs.getInt("alert_id"),
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getInt("return_id"),
                        rs.getString("rule_type"),
                        toLocalDate(rs.getDate("alert_date")),
                        rs.getString("alert_status"),
                        rs.getString("admin_remarks")));
            }
        }
        return alerts;
    }

    // ------------------------------------------------------------------

    private boolean customerExists(int customerId) throws SQLException {

        try (Connection con = open();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT 1 FROM customers WHERE customer_id = ?")) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /** Runs BASE_QUERY (with an optional single int parameter) and maps rows to objects. */
    private List<ReturnRecord> runQuery(String sql, Integer param) throws SQLException {

        List<ReturnRecord> records = new ArrayList<>();

        try (Connection con = open();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (param != null) {
                ps.setInt(1, param);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    records.add(mapRow(rs));
                }
            }
        }
        return records;
    }

    private ReturnRecord mapRow(ResultSet rs) throws SQLException {

        ReturnRecord r = new ReturnRecord(
                rs.getInt("return_id"),
                rs.getInt("order_item_id"),
                rs.getInt("customer_id"),
                rs.getString("customer_name"),
                rs.getString("product_name"),
                rs.getInt("quantity_requested"),
                rs.getDouble("unit_price"),
                rs.getString("reason"),
                toLocalDate(rs.getDate("request_date")),
                rs.getString("status"),
                rs.getString("rejection_reason"));

        if (rs.getString("product_condition") != null) {
            r.setInspection(
                    rs.getString("product_condition"),
                    rs.getString("inspection_result"),
                    rs.getString("remarks"),
                    toLocalDate(rs.getDate("inspection_date")));
        }

        BigDecimal refund = rs.getBigDecimal("refund_amount");
        if (refund != null) {
            r.setRefund(refund.doubleValue(),
                    rs.getString("refund_status"),
                    toLocalDate(rs.getDate("refund_date")));
        }

        if (rs.getString("replacement_product") != null) {
            r.setReplacement(
                    rs.getString("replacement_product"),
                    rs.getString("replacement_status"),
                    toLocalDate(rs.getDate("replacement_date")));
        }

        r.setFraudAlerts(rs.getInt("alert_count"), rs.getInt("pending_alert_count"));
        return r;
    }

    private Connection open() throws SQLException {

        Connection con = DatabaseConnection.getConnection();

        if (con == null) {
            throw new SQLException("Could not connect to the ReturnFlow database.");
        }
        return con;
    }

    private static LocalDate toLocalDate(java.sql.Date d) {
        return d == null ? null : d.toLocalDate();
    }
}

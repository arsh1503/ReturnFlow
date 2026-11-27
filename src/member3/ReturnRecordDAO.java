package member3;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import shared.DatabaseConnection;

public class ReturnRecordDAO {

   
    private static final String SELECT_RETURNS =
            "SELECT rr.return_id, c.customer_id, c.name AS customer_name, " +
            "       p.product_name, rr.quantity_requested, oi.unit_price, " +
            "       rr.reason, rr.request_date, rr.status, rr.rejection_reason, " +
            "       rr.inspection_condition, " +
            "       rf.resolution_type, rf.refund_amount, rf.deduction_amount, rf.processed_date, " +
            "       (SELECT COUNT(*) FROM fraud_alerts fa " +
            "         WHERE fa.return_id = rr.return_id) AS alert_count, " +
            "       (SELECT COUNT(*) FROM fraud_alerts fa " +
            "         WHERE fa.return_id = rr.return_id AND fa.alert_status = 'PENDING') AS pending_count " +
            "FROM return_requests rr " +
            "JOIN order_items oi ON rr.order_item_id = oi.order_item_id " +
            "JOIN orders o ON oi.order_id = o.order_id " +
            "JOIN customers c ON o.customer_id = c.customer_id " +
            "JOIN products p ON oi.product_id = p.product_id " +
            "LEFT JOIN refunds rf ON rf.return_id = rr.return_id";

    
    public List<ReturnRecord> findAll() throws SQLException {

        String sql = SELECT_RETURNS + " ORDER BY rr.return_id";

        
        try (Connection con = openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            return readReturns(ps);
        }
    }

    public ReturnRecord findByReturnId(int returnId)
            throws SQLException, RecordNotFoundException {

        String sql = SELECT_RETURNS + " WHERE rr.return_id = ?";

        try (Connection con = openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, returnId);                  // fills the ? safely
            List<ReturnRecord> list = readReturns(ps);

            if (list.isEmpty()) {
                throw new RecordNotFoundException("No return found with Return ID " + returnId + ".");
            }
            return list.get(0);
        }
    }

   
    public List<ReturnRecord> findByCustomerId(int customerId)
            throws SQLException, RecordNotFoundException {

        if (!customerExists(customerId)) {
            throw new RecordNotFoundException("No customer found with Customer ID " + customerId + ".");
        }

        String sql = SELECT_RETURNS + " WHERE c.customer_id = ? ORDER BY rr.return_id";

        try (Connection con = openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            return readReturns(ps);
        }
    }

    public List<FraudAlertRecord> findAllFraudAlerts() throws SQLException {

        String sql = "SELECT fa.alert_id, fa.customer_id, c.name, fa.return_id, fa.rule_type, " +
                     "       fa.alert_date, fa.alert_status, fa.admin_remarks " +
                     "FROM fraud_alerts fa " +
                     "JOIN customers c ON fa.customer_id = c.customer_id " +
                     "ORDER BY fa.alert_id";

        List<FraudAlertRecord> alerts = new ArrayList<>();

        try (Connection con = openConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {                       
                FraudAlertRecord alert = new FraudAlertRecord(
                        rs.getInt("alert_id"),
                        rs.getInt("customer_id"),
                        rs.getString("name"),
                        rs.getInt("return_id"),
                        rs.getString("rule_type"),
                        dateOnly(rs.getString("alert_date")),
                        rs.getString("alert_status"),
                        rs.getString("admin_remarks"));
                alerts.add(alert);
            }
        }
        return alerts;
    }

    
    private boolean customerExists(int customerId) throws SQLException {

        String sql = "SELECT customer_id FROM customers WHERE customer_id = ?";

        try (Connection con = openConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();        
            }
        }
    }

    private List<ReturnRecord> readReturns(PreparedStatement ps) throws SQLException {

        List<ReturnRecord> list = new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ReturnRecord r = new ReturnRecord();

                r.setReturnId(rs.getInt("return_id"));
                r.setCustomerId(rs.getInt("customer_id"));
                r.setCustomerName(rs.getString("customer_name"));
                r.setProductName(rs.getString("product_name"));
                r.setQuantity(rs.getInt("quantity_requested"));
                r.setUnitPrice(rs.getDouble("unit_price"));
                r.setReason(rs.getString("reason"));
                r.setRequestDate(dateOnly(rs.getString("request_date")));
                r.setStatus(rs.getString("status"));
                r.setRejectionReason(rs.getString("rejection_reason"));
                r.setInspectionCondition(rs.getString("inspection_condition"));

                
                r.setResolutionType(rs.getString("resolution_type"));
                r.setRefundAmount(rs.getDouble("refund_amount"));
                r.setDeductionAmount(rs.getDouble("deduction_amount"));
                r.setProcessedDate(dateOnly(rs.getString("processed_date")));

                r.setAlertCount(rs.getInt("alert_count"));
                r.setPendingAlertCount(rs.getInt("pending_count"));

                list.add(r);
            }
        }
        return list;
    }

    private Connection openConnection() throws SQLException {

        Connection con = DatabaseConnection.getConnection();

        if (con == null) {
            throw new SQLException("Could not connect to the ReturnFlow database.");
        }
        return con;
    }

   
    private String dateOnly(String dateText) {
        if (dateText == null) {
            return null;
        }
        if (dateText.length() > 10) {
            return dateText.substring(0, 10);
        }
        return dateText;
    }
}

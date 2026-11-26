
package member1;

import java.sql.*;
import shared.DatabaseConnection;

public class FraudDetector {

    public void checkCustomerFraud(int customerId, int returnId) {

        Connection con = DatabaseConnection.getConnection();

        try {

            // Rule 1: Too many return requests

            String query1 = "SELECT COUNT(*) AS total_returns " +
                    "FROM return_requests rr " +
                    "JOIN order_items oi ON rr.order_item_id = oi.order_item_id " +
                    "JOIN orders o ON oi.order_id = o.order_id " +
                    "WHERE o.customer_id = ? " +
                    "AND rr.request_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)";

            PreparedStatement ps1 = con.prepareStatement(query1);
            ps1.setInt(1, customerId);

            ResultSet rs1 = ps1.executeQuery();

            if (rs1.next()) {

                int totalReturns = rs1.getInt("total_returns");

                if (totalReturns > 3) {
                    createFraudAlert(
                            customerId,
                            returnId,
                            "TOO_MANY_RETURNS",
                            "Customer submitted more than 3 return requests in 30 days.");
                }
            }

            rs1.close();
            ps1.close();

            // Rule 2: Repeated damaged-product claims

            String query2 = "SELECT COUNT(*) AS damaged_claims " +
                    "FROM return_requests rr " +
                    "JOIN order_items oi ON rr.order_item_id = oi.order_item_id " +
                    "JOIN orders o ON oi.order_id = o.order_id " +
                    "WHERE o.customer_id = ? " +
                    "AND rr.request_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) " +
                    "AND LOWER(rr.reason) LIKE '%damaged%'";

            PreparedStatement ps2 = con.prepareStatement(query2);
            ps2.setInt(1, customerId);

            ResultSet rs2 = ps2.executeQuery();

            if (rs2.next()) {

                int damagedClaims = rs2.getInt("damaged_claims");

                if (damagedClaims >= 3) {
                    createFraudAlert(
                            customerId,
                            returnId,
                            "REPEATED_DAMAGED_CLAIMS",
                            "Customer submitted 3 or more damaged-product claims in 30 days.");
                }
            }

            rs2.close();
            ps2.close();

            // Rule 3: High-value return spike

            String query3 = "SELECT COALESCE(SUM(rr.quantity_requested * oi.unit_price), 0) AS total_value " +
                    "FROM return_requests rr " +
                    "JOIN order_items oi ON rr.order_item_id = oi.order_item_id " +
                    "JOIN orders o ON oi.order_id = o.order_id " +
                    "WHERE o.customer_id = ? " +
                    "AND rr.request_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)";

            PreparedStatement ps3 = con.prepareStatement(query3);
            ps3.setInt(1, customerId);

            ResultSet rs3 = ps3.executeQuery();

            if (rs3.next()) {

                double totalValue = rs3.getDouble("total_value");

                if (totalValue > 50000) {
                    createFraudAlert(
                            customerId,
                            returnId,
                            "HIGH_VALUE_RETURNS",
                            "Customer has return requests worth more than Rs. 50,000 in 30 days.");
                }
            }

            rs3.close();
            ps3.close();

        } catch (Exception e) {

            System.out.println(e);

        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }

    private void createFraudAlert(int customerId, int returnId, String ruleType, String description) {

        Connection con = DatabaseConnection.getConnection();

        try {

            if (con == null) {
                return;
            }

            String checkQuery = "SELECT COUNT(*) AS total FROM fraud_alerts " +
                    "WHERE customer_id = ? " +
                    "AND return_id = ? " +
                    "AND rule_type = ?";

            PreparedStatement checkPs = con.prepareStatement(checkQuery);

            checkPs.setInt(1, customerId);
            checkPs.setInt(2, returnId);
            checkPs.setString(3, ruleType);

            ResultSet rs = checkPs.executeQuery();

            if (rs.next() && rs.getInt("total") == 0) {

                String query = "INSERT INTO fraud_alerts " +
                        "(customer_id, return_id, rule_type, description, alert_date, alert_status) " +
                        "VALUES (?, ?, ?, ?, CURDATE(), 'PENDING')";

                PreparedStatement ps = con.prepareStatement(query);

                ps.setInt(1, customerId);
                ps.setInt(2, returnId);
                ps.setString(3, ruleType);
                ps.setString(4, description);

                ps.executeUpdate();

                System.out.println("Fraud alert generated: " + ruleType);

                ps.close();

            } else {

                System.out.println("Fraud alert already exists for this return: " + ruleType);
            }

            rs.close();
            checkPs.close();

        } catch (Exception e) {

            System.out.println(e);

        } finally {

            try {
                if (con != null) {
                    con.close();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }

}

package member1;

import java.sql.*;
import shared.DatabaseConnection;

public class FraudAdmin {

    // Display all pending fraud alerts

    public void viewPendingAlerts() {

        Connection con = DatabaseConnection.getConnection();

        try {

            String query = "SELECT fa.alert_id, fa.return_id, c.name, " +
                    "fa.rule_type, fa.description, fa.alert_date " +
                    "FROM fraud_alerts fa " +
                    "JOIN customers c ON fa.customer_id = c.customer_id " +
                    "WHERE fa.alert_status = 'PENDING'";

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(query);

            System.out.println("\n===== PENDING FRAUD ALERTS =====");

            boolean found = false;

            while (rs.next()) {

                found = true;

                System.out.println("\n----------------------------");
                System.out.println("Alert ID: " + rs.getInt("alert_id"));
                System.out.println("Return ID: " + rs.getInt("return_id"));
                System.out.println("Customer: " + rs.getString("name"));
                System.out.println("Rule: " + rs.getString("rule_type"));
                System.out.println("Description: " + rs.getString("description"));
                System.out.println("Date: " + rs.getDate("alert_date"));
                System.out.println("----------------------------");
            }

            if (!found) {
                System.out.println("No pending fraud alerts found.");
            }

            rs.close();
            st.close();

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

    // Approve or reject a fraud alert

    public void reviewAlert(int alertId, String decision, String remarks) {

        Connection con = DatabaseConnection.getConnection();

        try {

            if (con == null) {
                return;
            }

            con.setAutoCommit(false);

            String selectQuery = "SELECT return_id FROM fraud_alerts " +
                    "WHERE alert_id = ? AND alert_status = 'PENDING'";

            PreparedStatement selectPs = con.prepareStatement(selectQuery);
            selectPs.setInt(1, alertId);

            ResultSet rs = selectPs.executeQuery();

            if (!rs.next()) {
                System.out.println("Alert not found or already reviewed.");
                con.rollback();
                return;
            }

            int returnId = rs.getInt("return_id");

            String alertQuery = "UPDATE fraud_alerts SET " +
                    "alert_status = ?, admin_decision = ?, admin_remarks = ? " +
                    "WHERE alert_id = ?";

            PreparedStatement alertPs = con.prepareStatement(alertQuery);

            alertPs.setString(1, decision);
            alertPs.setString(2, decision);
            alertPs.setString(3, remarks);
            alertPs.setInt(4, alertId);

            alertPs.executeUpdate();

            String returnQuery;

            if (decision.equals("APPROVED")) {

                returnQuery = "UPDATE return_requests SET status = 'PENDING', " +
                        "rejection_reason = NULL WHERE return_id = ?";

            } else {

                returnQuery = "UPDATE return_requests SET status = 'REJECTED', " +
                        "rejection_reason = ? WHERE return_id = ?";
            }

            PreparedStatement returnPs = con.prepareStatement(returnQuery);

            if (decision.equals("APPROVED")) {
                returnPs.setInt(1, returnId);
            } else {
                returnPs.setString(1, remarks);
                returnPs.setInt(2, returnId);
            }

            returnPs.executeUpdate();

            con.commit();

            System.out.println("Fraud alert reviewed successfully!");
            System.out.println("Return request updated successfully!");

        } catch (Exception e) {

            try {
                if (con != null) {
                    con.rollback();
                }
            } catch (Exception ex) {
                System.out.println(ex);
            }

            System.out.println(e);

        } finally {

            try {
                if (con != null) {
                    con.setAutoCommit(true);
                    con.close();
                }
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }
}

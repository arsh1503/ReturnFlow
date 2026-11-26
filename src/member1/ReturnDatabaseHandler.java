package member1;

import java.sql.*;
import shared.DatabaseConnection;

public class ReturnDatabaseHandler {

    public boolean addReturnRequest(ReturnRequest request) {

        ReturnValidator validator = new ReturnValidator();

        boolean eligible = validator.isEligible(
                request.getOrderItemId(),
                request.getQuantityRequested());

        if (!eligible) {
            return false;
        }

        String query = "INSERT INTO return_requests " +
                "(order_item_id, quantity_requested, reason, request_date, status) " +
                "VALUES (?, ?, ?, CURDATE(), ?)";

        String customerQuery = "SELECT o.customer_id " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "WHERE oi.order_item_id = ?";

        int customerId = 0;

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, request.getOrderItemId());
                ps.setInt(2, request.getQuantityRequested());
                ps.setString(3, request.getReason());
                ps.setString(4, request.getStatus());

                int rows = ps.executeUpdate();

                if (rows == 0) {
                    System.out.println("Failed to submit return request.");
                    return false;
                }

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        request.setReturnId(rs.getInt(1));
                    } else {
                        System.out.println("Could not retrieve Return ID.");
                        return false;
                    }
                }
            }

            try (PreparedStatement customerPs =
                    con.prepareStatement(customerQuery)) {

                customerPs.setInt(1, request.getOrderItemId());

                try (ResultSet customerRs = customerPs.executeQuery()) {
                    if (customerRs.next()) {
                        customerId = customerRs.getInt("customer_id");
                    }
                }
            }

        } catch (SQLException e) {
            System.out.println("Error submitting return: " + e.getMessage());
            return false;
        }

        System.out.println("Return request submitted successfully!");
        System.out.println("Return ID: " + request.getReturnId());

        // Run fraud detection after successfully saving the request.
        if (customerId > 0) {

            FraudDetector detector = new FraudDetector();

            detector.checkCustomerFraud(
                    customerId, request.getReturnId());
        }

        return true;
    }
}

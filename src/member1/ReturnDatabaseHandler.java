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
            System.out.println("Return request rejected by eligibility rules.");
            return false;
        }

        Connection con = DatabaseConnection.getConnection();

        try {

            String query = "INSERT INTO return_requests " +
                    "(order_item_id, quantity_requested, reason, request_date, status) " +
                    "VALUES (?, ?, ?, CURDATE(), ?)";

            PreparedStatement ps = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS);

            ps.setInt(1, request.getOrderItemId());
            ps.setInt(2, request.getQuantityRequested());
            ps.setString(3, request.getReason());
            ps.setString(4, request.getStatus());

            int rows = ps.executeUpdate();

            if (rows > 0) {

                ResultSet rs = ps.getGeneratedKeys();

                if (rs.next()) {
                    request.setReturnId(rs.getInt(1));
                }

                int customerId = 0;

                String customerQuery = "SELECT o.customer_id " +
                        "FROM order_items oi " +
                        "JOIN orders o ON oi.order_id = o.order_id " +
                        "WHERE oi.order_item_id = ?";

                PreparedStatement customerPs = con.prepareStatement(customerQuery);

                customerPs.setInt(1, request.getOrderItemId());

                ResultSet customerRs = customerPs.executeQuery();

                if (customerRs.next()) {
                    customerId = customerRs.getInt("customer_id");
                }

                customerRs.close();
                customerPs.close();

                System.out.println("Return request submitted successfully!");
                System.out.println("Return ID: " + request.getReturnId());

                rs.close();
                ps.close();
                con.close();

                if (customerId > 0) {

                    FraudDetector detector = new FraudDetector();

                    detector.checkCustomerFraud(customerId, request.getReturnId());
                }

                return true;
            }

            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }

        return false;
    }
}

package member1;

import java.sql.*;
import shared.DatabaseConnection;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReturnValidator {

    public boolean isEligible(int orderItemId, int quantity) {

        Connection con = DatabaseConnection.getConnection();

        try {

            String query = "SELECT oi.quantity, o.order_status, " +
                    "o.delivery_date, p.return_window_days, " +
                    "COALESCE(SUM(rr.quantity_requested), 0) AS already_requested " +
                    "FROM order_items oi " +
                    "JOIN orders o ON oi.order_id = o.order_id " +
                    "JOIN products p ON oi.product_id = p.product_id " +
                    "LEFT JOIN return_requests rr ON oi.order_item_id = rr.order_item_id " +
                    "AND rr.status <> 'REJECTED' " +
                    "WHERE oi.order_item_id = ? " +
                    "GROUP BY oi.order_item_id, oi.quantity, o.order_status, " +
                    "o.delivery_date, p.return_window_days";

            PreparedStatement ps = con.prepareStatement(query);

            ps.setInt(1, orderItemId);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int purchasedQuantity = rs.getInt("quantity");
                int alreadyRequested = rs.getInt("already_requested");
                String orderStatus = rs.getString("order_status");
                Date deliveryDate = rs.getDate("delivery_date");
                int returnWindow = rs.getInt("return_window_days");

                if (!orderStatus.equalsIgnoreCase("DELIVERED")) {
                    System.out.println("Order is not delivered.");
                    return false;
                }

                if (quantity <= 0 || quantity + alreadyRequested > purchasedQuantity) {
                    System.out.println("Invalid return quantity.");
                    return false;
                }

                LocalDate delivery = deliveryDate.toLocalDate();
                LocalDate today = LocalDate.now();

                long difference = ChronoUnit.DAYS.between(delivery, today);

                if (difference < 0 || difference > returnWindow) {
                    System.out.println("Return window has expired or is invalid.");
                    return false;
                }

                System.out.println("Return request is eligible!");
                return true;

            } else {

                System.out.println("Invalid order item ID.");
                return false;
            }

        } catch (Exception e) {

            System.out.println(e);
            return false;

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

package member1;

import java.sql.*;
import shared.DatabaseConnection;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ReturnValidator {

    public boolean isEligible(int orderItemId, int quantity) {

        // Check basic input first.
        if (orderItemId <= 0) {
            System.out.println("Invalid Order Item ID. Enter a valid ID.");
            return false;
        }

        if (quantity <= 0) {
            System.out.println("Invalid quantity. You must return at least 1 item.");
            return false;
        }

        String query =
                "SELECT oi.quantity, o.order_status, " +
                "o.delivery_date, p.return_window_days, " +
                "COALESCE(SUM(rr.quantity_requested), 0) AS already_requested " +
                "FROM order_items oi " +
                "JOIN orders o ON oi.order_id = o.order_id " +
                "JOIN products p ON oi.product_id = p.product_id " +
                "LEFT JOIN return_requests rr " +
                "ON oi.order_item_id = rr.order_item_id " +
                "AND rr.status <> 'REJECTED' " +
                "WHERE oi.order_item_id = ? " +
                "GROUP BY oi.order_item_id, oi.quantity, o.order_status, " +
                "o.delivery_date, p.return_window_days";

        try (Connection con = DatabaseConnection.getConnection()) {

            if (con == null) {
                System.out.println("Database connection failed.");
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(query)) {

                ps.setInt(1, orderItemId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println(
                                "Invalid Order Item ID. No matching order item found.");
                        return false;
                    }

                    int purchasedQuantity = rs.getInt("quantity");
                    int alreadyRequested = rs.getInt("already_requested");
                    int remainingQuantity =
                            purchasedQuantity - alreadyRequested;

                    String orderStatus = rs.getString("order_status");
                    Date deliveryDate = rs.getDate("delivery_date");
                    int returnWindow = rs.getInt("return_window_days");

                    // Check order delivery status.
                    if (!"DELIVERED".equalsIgnoreCase(orderStatus)) {
                        System.out.println(
                                "Return rejected: Order has not been delivered.");
                        System.out.println("Current order status: " + orderStatus);
                        return false;
                    }

                    // Check delivery date.
                    if (deliveryDate == null) {
                        System.out.println(
                                "Return rejected: Delivery date is missing.");
                        return false;
                    }

                    LocalDate delivery = deliveryDate.toLocalDate();
                    LocalDate today = LocalDate.now();

                    if (delivery.isAfter(today)) {
                        System.out.println(
                                "Return rejected: Delivery date cannot be in the future.");
                        return false;
                    }

                    long daysElapsed =
                            ChronoUnit.DAYS.between(delivery, today);

                    // Check return window.
                    if (daysElapsed > returnWindow) {

                        System.out.println("Return rejected: Return window expired.");
                        System.out.println("Allowed return period: "
                                + returnWindow + " days.");
                        System.out.println("Days since delivery: "
                                + daysElapsed + " days.");

                        return false;
                    }

                    // Check remaining quantity.
                    if (remainingQuantity <= 0) {
                        System.out.println(
                                "Return rejected: No remaining quantity available.");
                        System.out.println("Purchased quantity: "
                                + purchasedQuantity);
                        System.out.println("Already requested: "
                                + alreadyRequested);
                        return false;
                    }

                    if (quantity > remainingQuantity) {
                        System.out.println(
                                "Return rejected: Requested quantity exceeds remaining quantity.");
                        System.out.println("Purchased quantity: "
                                + purchasedQuantity);
                        System.out.println("Already requested: "
                                + alreadyRequested);
                        System.out.println("Remaining quantity: "
                                + remainingQuantity);
                        return false;
                    }

                    // All checks passed.
                    System.out.println("Return request is eligible!");
                    System.out.println("Product purchased quantity: "
                            + purchasedQuantity);
                    System.out.println("Previously requested quantity: "
                            + alreadyRequested);
                    System.out.println("Remaining return quantity: "
                            + remainingQuantity);
                    System.out.println("Days since delivery: "
                            + daysElapsed + " / " + returnWindow);

                    return true;
                }
            }

        } catch (SQLException e) {
            System.out.println("Eligibility validation failed: "
                    + e.getMessage());
            return false;
        }
    }
}

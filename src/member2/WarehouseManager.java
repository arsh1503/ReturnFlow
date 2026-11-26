import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Scanner;
import shared.*;

public class WarehouseManager {

    private HashMap<Integer, String> conditionMap;

    public WarehouseManager() {
        conditionMap = new HashMap<>();
        conditionMap.put(1, "INTACT");
        conditionMap.put(2, "DAMAGED");
        conditionMap.put(3, "WRONG_ITEM");
    }

    public void inspectReturns(Scanner sc) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return;

            if (!showReturns(conn, "APPROVED")) {
                System.out.println("No approved returns found.");
                conn.close();
                return;
            }

            System.out.print("\nEnter Return ID to inspect: ");
            int returnId = sc.nextInt();

            System.out.println("1. INTACT   2. DAMAGED   3. WRONG_ITEM");
            System.out.print("Enter condition: ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (!conditionMap.containsKey(choice)) {
                System.out.println("Invalid choice.");
                conn.close();
                return;
            }

            String condition = conditionMap.get(choice);

            String sql = "UPDATE return_requests SET inspection_condition = ?, status = 'INSPECTED' "
                       + "WHERE return_id = ? AND status = 'APPROVED'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, condition);
            ps.setInt(2, returnId);

            if (ps.executeUpdate() == 0) {
                System.out.println("Invalid Return ID or not in APPROVED status.");
                conn.close();
                return;
            }
            System.out.println("Return marked as " + condition);

            if (condition.equals("INTACT")) {
                int qty = getQuantityRequested(conn, returnId);
                updateStock(conn, returnId, qty);
                System.out.println("Stock increased by +" + qty + ".");
            }

            conn.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    public void processRefundOrReplacement(Scanner sc) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) return;

            if (!showReturns(conn, "INSPECTED")) {
                System.out.println("No inspected returns waiting.");
                conn.close();
                return;
            }

            System.out.print("\nEnter Return ID to process: ");
            int returnId = sc.nextInt();
            sc.nextLine();

            String condition = getCondition(conn, returnId);
            double amount = getOrderAmount(conn, returnId);

            if (condition == null) {
                System.out.println("Return ID not found.");
                conn.close();
                return;
            }

            String type = "REFUND";
            String status = "COMPLETED";
            double payout = 0.0;
            double deduction = 0.0;

            if (condition.equals("INTACT")) {
                System.out.println("1. 100% Refund   2. Replacement");
                System.out.print("Choose option: ");
                int opt = sc.nextInt();
                sc.nextLine();

                if (opt == 1) {
                    payout = amount;
                } else {
                    type = "REPLACEMENT";
                    int qty = getQuantityRequested(conn, returnId);
                    updateStock(conn, returnId, -qty);
                }
            } else if (condition.equals("DAMAGED")) {
                deduction = amount * 0.15;
                payout = amount - deduction;
            } else {
                type = "REJECTED";
                status = "REJECTED";
                deduction = amount;
            }

            runProcessingThread();
            saveRefund(conn, returnId, type, payout, deduction, status);

            System.out.println("Done! Resolution: " + type + " | Payout: Rs." + payout + " | Status: " + status);
            conn.close();
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void runProcessingThread() {
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    System.out.println("Processing transaction...");
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    System.out.println("Thread interrupted.");
                }
            }
        });
        t.start();
        try {
            t.join();
        } catch (InterruptedException e) {
            System.out.println("Thread error.");
        }
    }

    private boolean showReturns(Connection conn, String status) throws Exception {
        String sql = "SELECT return_id, order_item_id, quantity_requested, reason, inspection_condition "
                   + "FROM return_requests WHERE status = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, status);
        ResultSet rs = ps.executeQuery();

        System.out.println("\n--- " + status + " Returns ---");
        boolean found = false;
        while (rs.next()) {
            found = true;
            System.out.println("Return ID: " + rs.getInt("return_id")
                    + " | Order Item ID: " + rs.getInt("order_item_id")
                    + " | Qty: " + rs.getInt("quantity_requested")
                    + " | Reason: " + rs.getString("reason")
                    + " | Condition: " + rs.getString("inspection_condition"));
        }
        return found;
    }

    private int getQuantityRequested(Connection conn, int returnId) throws Exception {
        String sql = "SELECT quantity_requested FROM return_requests WHERE return_id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, returnId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getInt("quantity_requested");
        }
        return 1;
    }

    private void updateStock(Connection conn, int returnId, int change) throws Exception {
        String sql = "UPDATE products SET stock_qty = stock_qty + ? "
                   + "WHERE product_id = (SELECT product_id FROM order_items WHERE order_item_id = "
                   + "(SELECT order_item_id FROM return_requests WHERE return_id = ?))";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, change);
        ps.setInt(2, returnId);
        ps.executeUpdate();
    }

    private String getCondition(Connection conn, int returnId) throws Exception {
        String sql = "SELECT inspection_condition FROM return_requests WHERE return_id = ?";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setInt(1, returnId);
        ResultSet rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getString("inspection_condition");
        }
        return null;
    }

    private double getOrderAmount(Connection conn, int returnId) throws Exception {
        String sql1 = "SELECT order_item_id, quantity_requested FROM return_requests WHERE return_id = ?";
        PreparedStatement ps1 = conn.prepareStatement(sql1);
        ps1.setInt(1, returnId);
        ResultSet rs1 = ps1.executeQuery();

        if (rs1.next()) {
            int orderItemId = rs1.getInt("order_item_id");
            int qty = rs1.getInt("quantity_requested");

            String sql2 = "SELECT unit_price FROM order_items WHERE order_item_id = ?";
            PreparedStatement ps2 = conn.prepareStatement(sql2);
            ps2.setInt(1, orderItemId);
            ResultSet rs2 = ps2.executeQuery();

            if (rs2.next()) {
                return rs2.getDouble("unit_price") * qty;
            }
        }
        return 0.0;
    }

    private void saveRefund(Connection conn, int returnId, String type, double payout, double deduction, String status) throws Exception {
        String sql1 = "INSERT INTO refunds (return_id, resolution_type, refund_amount, deduction_amount) VALUES (?, ?, ?, ?)";
        PreparedStatement ps1 = conn.prepareStatement(sql1);
        ps1.setInt(1, returnId);
        ps1.setString(2, type);
        ps1.setDouble(3, payout);
        ps1.setDouble(4, deduction);
        ps1.executeUpdate();

        String sql2 = "UPDATE return_requests SET status = ? WHERE return_id = ?";
        PreparedStatement ps2 = conn.prepareStatement(sql2);
        ps2.setString(1, status);
        ps2.setInt(2, returnId);
        ps2.executeUpdate();
    }
}
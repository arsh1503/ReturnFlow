
package member1;

import java.sql.*;
import shared.DatabaseConnection;

public class ReturnDAO {

    public boolean addReturnRequest(ReturnRequest request) {

        Connection con = DatabaseConnection.getConnection();

        try {

            String query = "INSERT INTO return_requests " +
                    "(order_item_id, quantity_requested, reason, request_date, status) " +
                    "VALUES (?, ?, ?, CURDATE(), ?)";

            PreparedStatement ps = con.prepareStatement(
                    query, Statement.RETURN_GENERATED_KEYS
            );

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

                System.out.println("Return request submitted successfully!");
                System.out.println("Return ID: " + request.getReturnId());

                rs.close();
                ps.close();
                con.close();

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

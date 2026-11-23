package shared;
import java.sql.*;

public class DatabaseTest {

    public static void main(String[] args) {

        Connection con = DatabaseConnection.getConnection();

        try {

            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT * FROM customers"
            );

            System.out.println("\n===== CUSTOMERS =====");

            while (rs.next()) {

                System.out.println(
                    rs.getInt("customer_id") + " | " +
                    rs.getString("name") + " | " +
                    rs.getString("email")
                );
            }

            rs = st.executeQuery(
                "SELECT * FROM products"
            );

            System.out.println("\n===== PRODUCTS =====");

            while (rs.next()) {

                System.out.println(
                    rs.getInt("product_id") + " | " +
                    rs.getString("product_name") + " | " +
                    rs.getDouble("price")
                );
            }

            rs.close();
            st.close();
            con.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

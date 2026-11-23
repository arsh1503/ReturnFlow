
package shared;

import java.sql.*;

public class DatabaseConnection {

    public static Connection getConnection() {

        String url = "jdbc:mysql://localhost:3306/ReturnFlow";
        String userName = "root";
        String password = "PASSWORD";

        Connection con = null;

        try {
            con = DriverManager.getConnection(url, userName, password);
            System.out.println("Database connected successfully!");

        } catch (Exception e) {
            System.out.println(e);
        }

        return con;
    }

    public static void main(String[] args) {

        Connection con = getConnection();

        try {
            if (con != null) {
                con.close();
                System.out.println("Connection closed successfully!");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

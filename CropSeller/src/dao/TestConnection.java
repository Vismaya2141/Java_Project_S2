import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class TestConnection {

    private static final String URL =
        "jdbc:mysql://localhost:3306/CropSeller?useSSL=false&serverTimezone=UTC";
    private static final String USER = "cropseller";
    private static final String PASSWORD = "1234";

    public static void main(String[] args) {

        Connection con = null;

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            con = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("✅ Database Connected Successfully!");

        } catch (ClassNotFoundException e) {
            System.out.println("❌ MySQL Driver Not Found!");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("❌ Database Connection Failed!");
            e.printStackTrace();

        } finally {
            try {
                if (con != null) {
                    con.close();
                    System.out.println("Connection Closed.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:postgresql://localhost:5432/kutuphane";
    private static final String USER = "postgres";   // PostgreSQL kullanıcı adın
    private static final String PASSWORD = "123456"; // PostgreSQL şifren

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
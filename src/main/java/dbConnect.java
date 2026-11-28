import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates a MySQL connection using environment variables. */
public class dbConnect {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/studata?useSSL=false&serverTimezone=UTC";

    public Connection getConnection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || url.trim().isEmpty()) url = DEFAULT_URL;
        if (user == null || user.trim().isEmpty()) user = "root";
        if (password == null) password = "";
        return DriverManager.getConnection(url, user, password);
    }
}

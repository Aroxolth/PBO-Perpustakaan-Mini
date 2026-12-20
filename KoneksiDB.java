import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Menyediakan koneksi JDBC ke database MySQL. */
public class KoneksiDB {

    private static final String URL =
        "jdbc:mysql://localhost:3306/db_perpustakaan?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";   // ganti jika MySQL kamu memakai password

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

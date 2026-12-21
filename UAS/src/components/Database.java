package components;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility koneksi JDBC PostgreSQL.
 * Konfigurasi dapat diubah langsung di konstanta default atau melalui environment variable:
 * DB_URL, DB_USER, DB_PASSWORD.
 */
public class Database {
    public static final String URL = System.getenv().getOrDefault(
            "DB_URL", "jdbc:postgresql://localhost:5432/lingoquest");
    public static final String USER = System.getenv().getOrDefault(
            "DB_USER", "postgres");
    public static final String PASSWORD = System.getenv().getOrDefault(
            "DB_PASSWORD", "240424");

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException(
                    "Driver PostgreSQL (org.postgresql.Driver) tidak ditemukan. "
                            + "Pastikan postgresql-42.7.3.jar ada di classpath atau jalankan via Maven.",
                    e);
        }
    }

    private Database() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }
}

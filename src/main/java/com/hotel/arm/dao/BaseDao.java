// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.DatabaseConnection;

// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Connection;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.PreparedStatement;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.SQLException;

/**
 * Barcha DAO sinflari uchun umumiy JDBC va audit yordamchi metodlarini beradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public abstract class BaseDao {
    /**
     * Yangi JDBC ulanishini qaytaradi.
     *
     * @return JDBC ulanishi
     * @throws SQLException ulanishda error bo'lsa
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    protected Connection getConnection() throws SQLException {
        // Izoh: Natija qaytariladi.
        return DatabaseConnection.connection();
    }

    /**
     * Audit jurnaliga yozuv qo'shadi.
     *
     * @param connection existing JDBC ulanishi
     * @param tableName table name
     * @param action bajarilgan action type
     * @param description qisqa izoh
     * @throws SQLException audit yozishda error bo'lsa
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    protected void writeAudit(Connection connection, String tableName, String action, String description) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                INSERT INTO audit_log (table_name, action, username, description)
                VALUES (?, ?, ?, ?)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setString(1, tableName);
            // Izoh: Amal bajariladi.
            statement.setString(2, action);
            // Izoh: Amal bajariladi.
            statement.setString(3, DatabaseConnection.currentUsername());
            // Izoh: Amal bajariladi.
            statement.setString(4, description);
            // Izoh: Amal bajariladi.
            statement.executeUpdate();
        }
    }

    /**
     * SQLException obyektini unchecked xatoga aylantiradi.
     *
     * @param error SQL xatosi
     * @return RuntimeException type
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    protected RuntimeException convertError(SQLException error) {
        // Izoh: Natija qaytariladi.
        return new RuntimeException("Ma'lumotlar bazasi xatosi: " + error.getMessage(), error);
    }
}

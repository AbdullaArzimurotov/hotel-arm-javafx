// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.AdminProfile;

// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Connection;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.DatabaseMetaData;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.PreparedStatement;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.ResultSet;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.SQLException;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Statement;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

/**
 * Admin profili uchun JDBC amallari.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class AdminProfileDao extends BaseDao {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void prepareSchema(String defaultPasswordHash) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Shart tekshiriladi.
            if (!tableExists(connection) && !tableExistsInMetadata(connection)) {
                // Izoh: Amal bajariladi.
                createTable(connection);
            }
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (Statement statement = connection.createStatement();
                 // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                 ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM admin_profiles")) {
                // Izoh: Amal bajariladi.
                result.next();
                // Izoh: Shart tekshiriladi.
                if (result.getInt(1) == 0) {
                    // Izoh: Amal bajariladi.
                    createDefaultAdmin(connection, defaultPasswordHash);
                }
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Shart tekshiriladi.
            if (tableNotFound(error)) {
                // Izoh: Amal bajariladi.
                createTableAndDefaultAdmin(defaultPasswordHash);
                // Izoh: Amal bajariladi.
                return;
            }
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean tableExists(Connection connection) throws SQLException {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (PreparedStatement statement = connection.prepareStatement("SELECT 1 FROM admin_profiles LIMIT 1");
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             ResultSet result = statement.executeQuery()) {
            // Izoh: Natija qaytariladi.
            return true;
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Shart tekshiriladi.
            if (tableNotFound(error)) {
                // Izoh: Natija qaytariladi.
                return false;
            }
            // Izoh: Xato yuqoriga uzatiladi.
            throw error;
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean tableExistsInMetadata(Connection connection) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        DatabaseMetaData metaData = connection.getMetaData();
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (ResultSet result = metaData.getTables(null, "public", "admin_profiles", new String[]{"TABLE"})) {
            // Izoh: Natija qaytariladi.
            return result.next();
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void createTable(Connection connection) throws SQLException {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Statement statement = connection.createStatement()) {
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS admin_profiles (
                        id_admin      SERIAL PRIMARY KEY,
                        login         VARCHAR(80)  NOT NULL UNIQUE,
                        password_hash VARCHAR(255) NOT NULL,
                        display_name  VARCHAR(160) NOT NULL,
                        photo_path    TEXT,
                        updated_at    TIMESTAMP DEFAULT NOW()
                    )
                    """);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void createTableAndDefaultAdmin(String defaultPasswordHash) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            createTable(connection);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (Statement statement = connection.createStatement();
                 // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                 ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM admin_profiles")) {
                // Izoh: Amal bajariladi.
                result.next();
                // Izoh: Shart tekshiriladi.
                if (result.getInt(1) == 0) {
                    // Izoh: Amal bajariladi.
                    createDefaultAdmin(connection, defaultPasswordHash);
                }
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean tableNotFound(SQLException error) {
        // Izoh: Natija qaytariladi.
        return "42P01".equals(error.getSQLState());
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Optional<AdminProfile> findByLogin(String login) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT id_admin, login, password_hash, display_name, photo_path
                FROM admin_profiles
                WHERE lower(login) = lower(?)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setString(1, login);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Shart tekshiriladi.
                if (result.next()) {
                    // Izoh: Natija qaytariladi.
                    return Optional.of(mapProfile(result));
                }
            }
            // Izoh: Natija qaytariladi.
            return Optional.empty();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Optional<AdminProfile> findById(int id) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT id_admin, login, password_hash, display_name, photo_path
                FROM admin_profiles
                WHERE id_admin = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setInt(1, id);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Shart tekshiriladi.
                if (result.next()) {
                    // Izoh: Natija qaytariladi.
                    return Optional.of(mapProfile(result));
                }
            }
            // Izoh: Natija qaytariladi.
            return Optional.empty();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public boolean isLoginTaken(String login, int currentId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT COUNT(*)
                FROM admin_profiles
                WHERE lower(login) = lower(?) AND id_admin <> ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setString(1, login);
            // Izoh: Amal bajariladi.
            statement.setInt(2, currentId);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Amal bajariladi.
                result.next();
                // Izoh: Natija qaytariladi.
                return result.getInt(1) > 0;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void updateProfile(int id, String login, String displayName, String photoPath) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                UPDATE admin_profiles
                SET login = ?, display_name = ?, photo_path = ?, updated_at = NOW()
                WHERE id_admin = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setString(1, login);
            // Izoh: Amal bajariladi.
            statement.setString(2, displayName);
            // Izoh: Amal bajariladi.
            statement.setString(3, photoPath);
            // Izoh: Amal bajariladi.
            statement.setInt(4, id);
            // Izoh: Amal bajariladi.
            statement.executeUpdate();
            // Izoh: Amal bajariladi.
            writeAudit(connection, "admin_profiles", "UPDATE", "Admin profile updated: " + login);
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void updatePasswordHash(int id, String newPasswordHash) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                UPDATE admin_profiles
                SET password_hash = ?, updated_at = NOW()
                WHERE id_admin = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setString(1, newPasswordHash);
            // Izoh: Amal bajariladi.
            statement.setInt(2, id);
            // Izoh: Amal bajariladi.
            statement.executeUpdate();
            // Izoh: Amal bajariladi.
            writeAudit(connection, "admin_profiles", "UPDATE", "Admin password updated");
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void createDefaultAdmin(Connection connection, String defaultPasswordHash) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                INSERT INTO admin_profiles (login, password_hash, display_name, photo_path)
                VALUES ('hotel_admin', ?, 'Hotel administrator', NULL)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setString(1, defaultPasswordHash);
            // Izoh: Amal bajariladi.
            statement.executeUpdate();
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private AdminProfile mapProfile(ResultSet result) throws SQLException {
        // Izoh: Natija qaytariladi.
        return new AdminProfile(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getInt("id_admin"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("login"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("password_hash"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("display_name"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("photo_path")
        );
    }
}

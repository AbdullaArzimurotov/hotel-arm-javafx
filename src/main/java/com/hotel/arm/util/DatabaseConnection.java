// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.AdminProfile;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.AdminProfileService;

// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Connection;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.DriverManager;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.SQLException;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Properties;

/**
 * PostgreSQL ma'lumotlar bazasiga JDBC orqali ulanishni va joriy admin sessiyasini boshqaradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class DatabaseConnection {
    /** Standart connection manzili. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static String databaseUrl = System.getProperty(
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            "hotel.db.url",
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            System.getenv().getOrDefault("HOTEL_DB_URL", "jdbc:postgresql://localhost:5432/hotel_arm")
    );
    /** PostgreSQL bilan ishlash uchun texnik username. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static String databaseUser = System.getProperty(
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            "hotel.db.user",
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            System.getenv().getOrDefault("HOTEL_DB_USER", "hotel_admin")
    );
    /** PostgreSQL bilan ishlash uchun texnik password. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static String databasePassword = System.getProperty(
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            "hotel.db.password",
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            System.getenv().getOrDefault("HOTEL_DB_PASSWORD", "hotel2026")
    );
    /** Joriy dastur admini login name. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static String currentUsername;
    /** Joriy dastur adminining ko'rsatiladigan name. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static String currentAdminName;
    /** Joriy dastur adminining mapProfile imagei manzili. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static String currentProfilePhoto;
    /** Joriy dastur adminining id value. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static int currentAdminId;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private DatabaseConnection() {
    }

    /**
     * Kiritilgan admin login va parolini dastur profillari jadvali orqali tekshiradi.
     *
     * @param username username name
     * @param password username paroli
     * @return connection muvaffaqiyatli bo'lsa true
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static boolean verifyLogin(String username, String password) {
        // Izoh: Natija qaytariladi.
        return new AdminProfileService()
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .login(username, password)
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .map(admin -> {
                    // Izoh: Amal bajariladi.
                    setCurrentAdmin(admin);
                    // Izoh: Natija qaytariladi.
                    return true;
                })
                // Izoh: Amal bajariladi.
                .orElse(false);
    }

    /**
     * Har bir DAO chaqiruvi uchun yangi JDBC ulanishini yaratadi.
     *
     * @return faol JDBC ulanishi
     * @throws SQLException ulanishda error bo'lsa
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static Connection connection() throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Properties settings = new Properties();
        // Izoh: Amal bajariladi.
        settings.setProperty("user", databaseUser);
        // Izoh: Amal bajariladi.
        settings.setProperty("password", databasePassword);
        // Izoh: Natija qaytariladi.
        return DriverManager.getConnection(databaseUrl, settings);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String currentUsername() {
        // Izoh: Natija qaytariladi.
        return currentUsername;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String databaseUrl() {
        // Izoh: Natija qaytariladi.
        return databaseUrl;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String databaseUser() {
        // Izoh: Natija qaytariladi.
        return databaseUser;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void setDatabaseUrl(String newUrl) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        databaseUrl = newUrl;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void setDatabaseCredentials(String username, String password) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        databaseUser = username;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        databasePassword = password;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static int currentAdminId() {
        // Izoh: Natija qaytariladi.
        return currentAdminId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String currentAdminName() {
        // Izoh: Natija qaytariladi.
        return currentAdminName == null || currentAdminName.isBlank()
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                ? currentUsername
                // Izoh: Amal bajariladi.
                : currentAdminName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String currentProfilePhoto() {
        // Izoh: Natija qaytariladi.
        return currentProfilePhoto;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void setCurrentAdmin(AdminProfile admin) {
        // Izoh: Shart tekshiriladi.
        if (admin == null) {
            // Izoh: Amal bajariladi.
            logout();
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentAdminId = admin.getId();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentUsername = admin.getLogin();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentAdminName = admin.getDisplayName();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentProfilePhoto = admin.getPhotoPath();
    }

    /**
     * Joriy username ma'lumotlarini tozalaydi.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void logout() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentUsername = null;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentAdminName = null;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentProfilePhoto = null;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentAdminId = 0;
    }
}

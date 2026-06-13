// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.AdminProfileDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.AdminProfile;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.PasswordHasher;

// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

/**
 * Admin profili va paroli bilan ishlash biznes qoidalari.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class AdminProfileService {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final String DEFAULT_PASSWORD_HASH =
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            "65536:KFfvevjTVCacx/2eyXJePA==:K2kSF5kwjpyUwygGl5mXuYGXb4oKMsUxL7Q2i+4+S7s=";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final int MIN_PASSWORD_LENGTH = 6;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final AdminProfileDao adminProfileDao = new AdminProfileDao();

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Optional<AdminProfile> login(String login, String password) {
        // Izoh: Amal bajariladi.
        prepareSchema();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String cleanLogin = clean(login);
        // Izoh: Shart tekshiriladi.
        if (cleanLogin.isBlank() || password == null || password.isBlank()) {
            // Izoh: Natija qaytariladi.
            return Optional.empty();
        }
        // Izoh: Natija qaytariladi.
        return adminProfileDao.findByLogin(cleanLogin)
                // Izoh: Amal bajariladi.
                .filter(admin -> PasswordHasher.verify(password, admin.getPasswordHash()));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public AdminProfile findProfile(int id) {
        // Izoh: Amal bajariladi.
        prepareSchema();
        // Izoh: Natija qaytariladi.
        return adminProfileDao.findById(id)
                // Izoh: Amal bajariladi.
                .orElseThrow(() -> new IllegalArgumentException("msg.error.select"));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public AdminProfile updateProfile(int id, String login, String displayName, String photoPath) {
        // Izoh: Amal bajariladi.
        prepareSchema();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String cleanLogin = clean(login);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String cleanName = clean(displayName);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String cleanImage = clean(photoPath);
        // Izoh: Shart tekshiriladi.
        if (cleanLogin.isBlank() || cleanName.isBlank()) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalArgumentException("msg.error.required");
        }
        // Izoh: Shart tekshiriladi.
        if (adminProfileDao.isLoginTaken(cleanLogin, id)) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalArgumentException("msg.error.login_taken");
        }
        // Izoh: Amal bajariladi.
        adminProfileDao.updateProfile(id, cleanLogin, cleanName, cleanImage.isBlank() ? null : cleanImage);
        // Izoh: Natija qaytariladi.
        return findProfile(id);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public AdminProfile updatePasswordHash(int id, String oldPassword, String newPassword, String repeatPassword) {
        // Izoh: Amal bajariladi.
        prepareSchema();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        AdminProfile admin = findProfile(id);
        // Izoh: Shart tekshiriladi.
        if (!PasswordHasher.verify(oldPassword, admin.getPasswordHash())) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalArgumentException("msg.error.old_password");
        }
        // Izoh: Shart tekshiriladi.
        if (newPassword == null || newPassword.length() < MIN_PASSWORD_LENGTH) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalArgumentException("msg.error.short_password");
        }
        // Izoh: Shart tekshiriladi.
        if (!newPassword.equals(repeatPassword)) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalArgumentException("msg.error.password_mismatch");
        }
        // Izoh: Amal bajariladi.
        adminProfileDao.updatePasswordHash(id, PasswordHasher.hash(newPassword));
        // Izoh: Natija qaytariladi.
        return findProfile(id);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void prepareSchema() {
        // Izoh: Amal bajariladi.
        adminProfileDao.prepareSchema(DEFAULT_PASSWORD_HASH);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private String clean(String value) {
        // Izoh: Natija qaytariladi.
        return value == null ? "" : value.trim();
    }
}

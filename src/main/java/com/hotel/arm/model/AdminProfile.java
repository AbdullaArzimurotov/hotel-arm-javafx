// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

/**
 * Dastur administratorining ichki profili.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class AdminProfile {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String login;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String passwordHash;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String displayName;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String photoPath;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public AdminProfile(int id, String login, String passwordHash, String displayName, String photoPath) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.id = id;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.login = login;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.passwordHash = passwordHash;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.displayName = displayName;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.photoPath = photoPath;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public int getId() {
        // Izoh: Natija qaytariladi.
        return id;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setId(int id) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.id = id;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getLogin() {
        // Izoh: Natija qaytariladi.
        return login;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setLogin(String login) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.login = login;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getPasswordHash() {
        // Izoh: Natija qaytariladi.
        return passwordHash;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setPasswordHash(String passwordHash) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.passwordHash = passwordHash;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getDisplayName() {
        // Izoh: Natija qaytariladi.
        return displayName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setDisplayName(String displayName) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.displayName = displayName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getPhotoPath() {
        // Izoh: Natija qaytariladi.
        return photoPath;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setPhotoPath(String photoPath) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.photoPath = photoPath;
    }
}

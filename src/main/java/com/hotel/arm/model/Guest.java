// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

/**
 * Guest ma'lumotlarini ifodalovchi model sinfi.
 * Sinfda F.I.O, pasport va phone raqami saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class Guest {
    /** Mehmonning noyob identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    /** Mehmonning to'liq ismi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String fullName;
    /** Mehmonning pasport ma'lumotlari. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String passportData;
    /** Mehmonning phone raqami. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String phoneNumber;
    /** Guest bilan bog'langan room raqami. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String roomNumber;
    /** Guest bilan bog'langan room type. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String roomType;
    /** Guest bilan bog'langan room status. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String roomStatus;

    /**
     * Bo'sh konstruktor JavaFX jadvali va formalar uchun kerak bo'ladi.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Guest() {
    }

    /**
     * Yangi guest obyektini yaratadi.
     *
     * @param id guest identifikatori
     * @param fullName guest F.I.O si
     * @param passportData pasport ma'lumotlari
     * @param phoneNumber phone raqami
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Guest(int id, String fullName, String passportData, String phoneNumber) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.id = id;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.fullName = fullName;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.passportData = passportData;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.phoneNumber = phoneNumber;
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
    public String getFullName() {
        // Izoh: Natija qaytariladi.
        return fullName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setFullName(String fullName) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.fullName = fullName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getPassportData() {
        // Izoh: Natija qaytariladi.
        return passportData;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setPassportData(String passportData) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.passportData = passportData;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getPhoneNumber() {
        // Izoh: Natija qaytariladi.
        return phoneNumber;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setPhoneNumber(String phoneNumber) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.phoneNumber = phoneNumber;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getRoomNumber() {
        // Izoh: Natija qaytariladi.
        return roomNumber;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setRoomNumber(String roomNumber) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomNumber = roomNumber;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getRoomType() {
        // Izoh: Natija qaytariladi.
        return roomType;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setRoomType(String roomType) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomType = roomType;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getRoomStatus() {
        // Izoh: Natija qaytariladi.
        return roomStatus;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setRoomStatus(String roomStatus) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomStatus = roomStatus;
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Override
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String toString() {
        // Izoh: Natija qaytariladi.
        return fullName + " (" + passportData + ")";
    }
}

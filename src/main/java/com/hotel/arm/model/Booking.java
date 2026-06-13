// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;

/**
 * Xonani oldindan band qilish yozuvini ifodalaydi.
 * Guest, room, sanalar va booking status shu modelda saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class Booking {
    /** Bronning noyob identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    /** Guest identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int guestId;
    /** Room identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int roomId;
    /** Booking start sanasi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private LocalDate startDate;
    /** Booking end sanasi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private LocalDate endDate;
    /** Booking status. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String status;
    /** Jadvalda ko'rsatish uchun guest F.I.O si. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String guestFullName;
    /** Jadvalda ko'rsatish uchun pasport ma'lumoti. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String passportData;
    /** Jadvalda ko'rsatish uchun phone raqami. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String phoneNumber;
    /** Jadvalda ko'rsatish uchun room raqami. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int roomNumber;
    /** Jadvalda ko'rsatish uchun room type. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String roomType;

    /**
     * Bo'sh konstruktor.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Booking() {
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
    public int getGuestId() {
        // Izoh: Natija qaytariladi.
        return guestId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setGuestId(int guestId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.guestId = guestId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public int getRoomId() {
        // Izoh: Natija qaytariladi.
        return roomId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setRoomId(int roomId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomId = roomId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public LocalDate getStartDate() {
        // Izoh: Natija qaytariladi.
        return startDate;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setStartDate(LocalDate startDate) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.startDate = startDate;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public LocalDate getEndDate() {
        // Izoh: Natija qaytariladi.
        return endDate;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setEndDate(LocalDate endDate) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.endDate = endDate;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getStatus() {
        // Izoh: Natija qaytariladi.
        return status;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setStatus(String status) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.status = status;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getGuestFullName() {
        // Izoh: Natija qaytariladi.
        return guestFullName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setGuestFullName(String guestFullName) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.guestFullName = guestFullName;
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
    public int getRoomNumber() {
        // Izoh: Natija qaytariladi.
        return roomNumber;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setRoomNumber(int roomNumber) {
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

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Override
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String toString() {
        // Izoh: Natija qaytariladi.
        return guestFullName + " - " + roomNumber + " (" + startDate + ")";
    }
}

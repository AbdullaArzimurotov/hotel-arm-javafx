// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDateTime;

/**
 * Mehmonning mehmonxonada stayCharge yozuvini ifodalaydi.
 * Kirish va logout vaqtlari, room va hisob ma'lumotlari saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class Stay {
    /** Yashash yozuvi identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    /** Guest identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int guestId;
    /** Room identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int roomId;
    /** Kirish vaqti. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private LocalDateTime checkInTime;
    /** Chiqish vaqti. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private LocalDateTime checkOutTime;
    /** Umumiy hisob summasi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal totalCost;
    /** Jadvalda ko'rsatish uchun guest F.I.O si. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String guestFullName;
    /** Jadvalda ko'rsatish uchun pasport ma'lumoti. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String passportData;
    /** Jadvalda ko'rsatish uchun room raqami. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int roomNumber;
    /** Jadvalda ko'rsatish uchun room type. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String roomType;
    /** Xonaning kunlik narxi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal dailyPrice;

    /**
     * Bo'sh konstruktor.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Stay() {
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
    public LocalDateTime getCheckInTime() {
        // Izoh: Natija qaytariladi.
        return checkInTime;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setCheckInTime(LocalDateTime checkInTime) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.checkInTime = checkInTime;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public LocalDateTime getCheckOutTime() {
        // Izoh: Natija qaytariladi.
        return checkOutTime;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setCheckOutTime(LocalDateTime checkOutTime) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.checkOutTime = checkOutTime;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BigDecimal getTotalCost() {
        // Izoh: Natija qaytariladi.
        return totalCost;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setTotalCost(BigDecimal totalCost) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.totalCost = totalCost;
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

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BigDecimal getDailyPrice() {
        // Izoh: Natija qaytariladi.
        return dailyPrice;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setDailyPrice(BigDecimal dailyPrice) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.dailyPrice = dailyPrice;
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Override
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String toString() {
        // Izoh: Natija qaytariladi.
        return guestFullName + " - " + roomNumber;
    }
}

// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;

/**
 * Mehmonxonadagi xonani ifodalovchi model sinfi.
 * Xonaning raqami, type, kunlik narxi va status saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class Room {
    /** Xonaning noyob identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    /** Room raqami. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int roomNumber;
    /** Room type. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String type;
    /** Xonaning bir sutkalik narxi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal dailyPrice;
    /** Xonaning joriy status. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String status;
    /** Xonaga bog'langan guest yoki booking ma'lumoti. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String linkedGuest;
    /** Xonaga bog'langan booking yoki stayCharge davri. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String linkedPeriod;

    /**
     * Bo'sh konstruktor JavaFX jadvali uchun ishlatiladi.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Room() {
    }

    /**
     * Room obyektini yaratadi.
     *
     * @param id room identifikatori
     * @param roomNumber room raqami
     * @param type room type
     * @param dailyPrice kunlik price
     * @param status room status
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Room(int id, int roomNumber, String type, BigDecimal dailyPrice, String status) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.id = id;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomNumber = roomNumber;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.type = type;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.dailyPrice = dailyPrice;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.status = status;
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
    public String getType() {
        // Izoh: Natija qaytariladi.
        return type;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setType(String type) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.type = type;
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
    public String getLinkedGuest() {
        // Izoh: Natija qaytariladi.
        return linkedGuest;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setLinkedGuest(String linkedGuest) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.linkedGuest = linkedGuest;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getLinkedPeriod() {
        // Izoh: Natija qaytariladi.
        return linkedPeriod;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setLinkedPeriod(String linkedPeriod) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.linkedPeriod = linkedPeriod;
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Override
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String toString() {
        // Izoh: Natija qaytariladi.
        return roomNumber + " - " + type;
    }
}

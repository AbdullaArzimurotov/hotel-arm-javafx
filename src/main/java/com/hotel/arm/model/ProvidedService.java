// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

/**
 * Mehmonning hisobiga qo'shilgan serviceItem yozuvini ifodalaydi.
 * Qaysi stayCharge yozuvi, qaysi serviceItem va quantity saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class ProvidedService {
    /** Ko'rsatilgan serviceItem identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    /** Yashash yozuvi identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int stayId;
    /** ServiceItem identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int serviceId;
    /** ServiceItem miqdori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int quantity;
    /** Jadvalda ko'rsatish uchun serviceItem name. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String serviceName;

    /**
     * Bo'sh konstruktor.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public ProvidedService() {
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
    public int getStayId() {
        // Izoh: Natija qaytariladi.
        return stayId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setStayId(int stayId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.stayId = stayId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public int getServiceId() {
        // Izoh: Natija qaytariladi.
        return serviceId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setServiceId(int serviceId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.serviceId = serviceId;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public int getQuantity() {
        // Izoh: Natija qaytariladi.
        return quantity;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setQuantity(int quantity) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.quantity = quantity;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getServiceName() {
        // Izoh: Natija qaytariladi.
        return serviceName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setServiceName(String serviceName) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.serviceName = serviceName;
    }
}

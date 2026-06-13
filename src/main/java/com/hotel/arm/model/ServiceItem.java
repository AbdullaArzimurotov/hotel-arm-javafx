// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;

/**
 * Mehmonxonada ko'rsatiladigan serviceItem modelini ifodalaydi.
 * ServiceItem name va narxi shu sinfda saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class ServiceItem {
    /** ServiceItem identifikatori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int id;
    /** ServiceItem name. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String serviceName;
    /** ServiceItem narxi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal price;

    /**
     * Bo'sh konstruktor.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public ServiceItem() {
    }

    /**
     * ServiceItem obyektini yaratadi.
     *
     * @param id serviceItem identifikatori
     * @param serviceName serviceItem name
     * @param price serviceItem narxi
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public ServiceItem(int id, String serviceName, BigDecimal price) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.id = id;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.serviceName = serviceName;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.price = price;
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
    public String getServiceName() {
        // Izoh: Natija qaytariladi.
        return serviceName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setServiceName(String serviceName) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.serviceName = serviceName;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BigDecimal getPrice() {
        // Izoh: Natija qaytariladi.
        return price;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setPrice(BigDecimal price) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.price = price;
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Override
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String toString() {
        // Izoh: Natija qaytariladi.
        return serviceName;
    }
}

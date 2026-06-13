// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.model;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;

/**
 * Hisob oynasida ko'rsatiladigan bitta qatorni ifodalaydi.
 * Qator name, miqdori, narxi va total summasi saqlanadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class BillLine {
    /** Hisob qatori name. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private String name;
    /** ServiceItem yoki stayCharge miqdori. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private int quantity;
    /** Bitta birlik narxi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal price;
    /** Qator bo'yicha total summa. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal total;

    /**
     * Bo'sh konstruktor.
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BillLine() {
    }

    /**
     * Hisob qatori obyektini yaratadi.
     *
     * @param name row name
     * @param quantity quantity
     * @param price birlik narxi
     * @param total total summa
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BillLine(String name, int quantity, BigDecimal price, BigDecimal total) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.name = name;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.quantity = quantity;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.price = price;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.total = total;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public String getName() {
        // Izoh: Natija qaytariladi.
        return name;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setName(String name) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.name = name;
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
    public BigDecimal getPrice() {
        // Izoh: Natija qaytariladi.
        return price;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setPrice(BigDecimal price) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.price = price;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BigDecimal getTotal() {
        // Izoh: Natija qaytariladi.
        return total;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setTotal(BigDecimal total) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.total = total;
    }
}

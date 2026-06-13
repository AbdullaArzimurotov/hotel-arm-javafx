// Izoh: Paket nomi belgilanadi.
package com.hotel.arm;

/**
 * IntelliJ IDEA orqali oddiy Java konfiguratsiyasida ishga tushirish uchun launcher sinf.
 * Bu sinf JavaFX Application sinfidan meros olmaydi, shuning uchun JavaFX runtime xatosi oldini oladi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class Launcher {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private Launcher() {
    }

    /**
     * Ilovani ishga tushiradi.
     *
     * @param args buyruq qatori argumentlari
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void main(String[] args) {
        // Izoh: Amal bajariladi.
        HotelApp.main(args);
    }
}

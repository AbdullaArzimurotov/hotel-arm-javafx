// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import java.util.Locale;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.MissingResourceException;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ResourceBundle;

/**
 * Ilovaning RU va UZ tillari uchun ResourceBundle obyektlarini boshqaradi.
 * Barcha oynalar sarlavhasi, tugmalar va xabarlar shu sinf orqali olinadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class LanguageManager {
    /** Lokalizatsiya fayllarining umumiy name. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final String BUNDLE_NAME = "i18n.messages";
    /** Joriy til, dastlab rus tili. */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static Locale currentLocale = Locale.forLanguageTag("ru");

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private LanguageManager() {
    }

    /**
     * Joriy til uchun ResourceBundle qaytaradi.
     *
     * @return joriy ResourceBundle
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static ResourceBundle resources() {
        // Izoh: Natija qaytariladi.
        return ResourceBundle.getBundle(BUNDLE_NAME, currentLocale);
    }

    /**
     * Til kodiga qarab joriy lokaleni o'zgartiradi.
     *
     * @param languageCode ru yoki uz
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void changeLanguage(String languageCode) {
        // Izoh: Shart tekshiriladi.
        if ("uz".equalsIgnoreCase(languageCode)) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            currentLocale = Locale.forLanguageTag("uz");
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } else {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            currentLocale = Locale.forLanguageTag("ru");
        }
    }

    /**
     * Kalit bo'yicha matnni qaytaradi.
     *
     * @param key i18n kaliti
     * @return lokalizatsiya qilingan text
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String text(String key) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Natija qaytariladi.
            return resources().getString(key);
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (MissingResourceException error) {
            // Izoh: Natija qaytariladi.
            return "!" + key + "!";
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String currentLanguageCode() {
        // Izoh: Natija qaytariladi.
        return "uz".equals(currentLocale.getLanguage()) ? "uz" : "ru";
    }
}

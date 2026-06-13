// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import java.util.LinkedHashMap;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Map;

/**
 * Room va booking uchun ishlatiladigan doimiy qiymatlar hamda lokalizatsiya yordamchilari.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class LookupValues {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_STATUS_FREE = "free";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_STATUS_OCCUPIED = "occupied";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_STATUS_BOOKED = "booked";

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String BOOKING_STATUS_ACTIVE = "active";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String BOOKING_STATUS_DONE = "completed";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String BOOKING_STATUS_CANCELLED = "cancelled";

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_TYPE_SINGLE = "single";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_TYPE_DOUBLE = "double";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_TYPE_MULTI = "multi_bed";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_TYPE_JUNIOR = "junior_suite";
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static final String ROOM_TYPE_LUX = "suite";

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private LookupValues() {
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static Map<String, String> roomStatusOptions(boolean withAll) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Map<String, String> map = new LinkedHashMap<>();
        // Izoh: Shart tekshiriladi.
        if (withAll) {
            // Izoh: Amal bajariladi.
            map.put(LanguageManager.text("filter.all"), "");
        }
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.status.free"), ROOM_STATUS_FREE);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.status.occupied"), ROOM_STATUS_OCCUPIED);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.status.booked"), ROOM_STATUS_BOOKED);
        // Izoh: Natija qaytariladi.
        return map;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static Map<String, String> roomTypeOptions() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Map<String, String> map = new LinkedHashMap<>();
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.type.single"), ROOM_TYPE_SINGLE);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.type.double"), ROOM_TYPE_DOUBLE);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.type.multi"), ROOM_TYPE_MULTI);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.type.junior"), ROOM_TYPE_JUNIOR);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("room.type.lux"), ROOM_TYPE_LUX);
        // Izoh: Natija qaytariladi.
        return map;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static Map<String, String> bookingStatusOptions(boolean withAll) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Map<String, String> map = new LinkedHashMap<>();
        // Izoh: Shart tekshiriladi.
        if (withAll) {
            // Izoh: Amal bajariladi.
            map.put(LanguageManager.text("filter.all"), "");
        }
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("booking.status.active"), BOOKING_STATUS_ACTIVE);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("booking.status.done"), BOOKING_STATUS_DONE);
        // Izoh: Amal bajariladi.
        map.put(LanguageManager.text("booking.status.cancelled"), BOOKING_STATUS_CANCELLED);
        // Izoh: Natija qaytariladi.
        return map;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String localizeRoomStatus(String status) {
        // Izoh: Shart tekshiriladi.
        if (ROOM_STATUS_FREE.equalsIgnoreCase(status)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.status.free");
        }
        // Izoh: Shart tekshiriladi.
        if (ROOM_STATUS_OCCUPIED.equalsIgnoreCase(status)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.status.occupied");
        }
        // Izoh: Shart tekshiriladi.
        if (ROOM_STATUS_BOOKED.equalsIgnoreCase(status)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.status.booked");
        }
        // Izoh: Natija qaytariladi.
        return cleanValue(status);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String localizeRoomType(String type) {
        // Izoh: Shart tekshiriladi.
        if (ROOM_TYPE_SINGLE.equalsIgnoreCase(type)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.type.single");
        }
        // Izoh: Shart tekshiriladi.
        if (ROOM_TYPE_DOUBLE.equalsIgnoreCase(type)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.type.double");
        }
        // Izoh: Shart tekshiriladi.
        if (ROOM_TYPE_MULTI.equalsIgnoreCase(type)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.type.multi");
        }
        // Izoh: Shart tekshiriladi.
        if (ROOM_TYPE_JUNIOR.equalsIgnoreCase(type)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.type.junior");
        }
        // Izoh: Shart tekshiriladi.
        if (ROOM_TYPE_LUX.equalsIgnoreCase(type)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("room.type.lux");
        }
        // Izoh: Natija qaytariladi.
        return cleanValue(type);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String localizeBookingStatus(String status) {
        // Izoh: Shart tekshiriladi.
        if (BOOKING_STATUS_ACTIVE.equalsIgnoreCase(status)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("booking.status.active");
        }
        // Izoh: Shart tekshiriladi.
        if (BOOKING_STATUS_DONE.equalsIgnoreCase(status)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("booking.status.done");
        }
        // Izoh: Shart tekshiriladi.
        if (BOOKING_STATUS_CANCELLED.equalsIgnoreCase(status)) {
            // Izoh: Natija qaytariladi.
            return LanguageManager.text("booking.status.cancelled");
        }
        // Izoh: Natija qaytariladi.
        return cleanValue(status);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String cleanValue(String value) {
        // Izoh: Natija qaytariladi.
        return value == null || value.isBlank() ? LanguageManager.text("details.none") : value;
    }
}

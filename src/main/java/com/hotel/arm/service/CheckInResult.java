// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;

/**
 * Joylashtirish natijasida kerak bo'ladigan obyektlarni bitta javobda qaytaradi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public record CheckInResult(Stay stay, Guest guest, Room room, Booking booking) {
}

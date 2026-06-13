// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.BookingDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.GuestDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.RoomDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;

// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Bronlash bilan bog'liq biznes qoidalari va DAO chaqiriqlarini bir joyga yig'adi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class BookingService {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final GuestDao guestDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final RoomDao roomDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final BookingDao bookingDao;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BookingService() {
        // Izoh: Amal bajariladi.
        this(new GuestDao(), new RoomDao(), new BookingDao());
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BookingService(GuestDao guestDao, RoomDao roomDao, BookingDao bookingDao) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.guestDao = guestDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomDao = roomDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.bookingDao = bookingDao;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Room> findAvailableRooms(LocalDate start, LocalDate end, String roomType) {
        // Izoh: Natija qaytariladi.
        return roomDao.findAvailableRooms(start, end, roomType);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> findActiveBookings() {
        // Izoh: Natija qaytariladi.
        return bookingDao.findActiveBookings();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> bookingHistory(String searchText, String status) {
        // Izoh: Natija qaytariladi.
        return bookingDao.findHistory(searchText, status);
    }

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public Booking book(Room room, String fullName, String passport, String phone,
                               // Izoh: Ushbu qator kod oqimini belgilaydi.
                               LocalDate start, LocalDate end) {
        // Izoh: Shart tekshiriladi.
        if (!roomDao.isRoomAvailable(room.getId(), start, end)) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalStateException("Room selected sanalarda band.");
        }

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest guest = guestDao.findByPassport(passport)
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .map(existing -> {
                    // Izoh: Amal bajariladi.
                    existing.setFullName(fullName);
                    // Izoh: Amal bajariladi.
                    existing.setPhoneNumber(phone);
                    // Izoh: Amal bajariladi.
                    guestDao.update(existing);
                    // Izoh: Natija qaytariladi.
                    return existing;
                })
                // Izoh: Amal bajariladi.
                .orElseGet(() -> guestDao.save(new Guest(0, fullName, passport, phone)));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Booking booking = new Booking();
        // Izoh: Amal bajariladi.
        booking.setGuestId(guest.getId());
        // Izoh: Amal bajariladi.
        booking.setRoomId(room.getId());
        // Izoh: Amal bajariladi.
        booking.setStartDate(start);
        // Izoh: Amal bajariladi.
        booking.setEndDate(end);
        // Izoh: Amal bajariladi.
        booking.setStatus(LookupValues.BOOKING_STATUS_ACTIVE);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Booking saved = bookingDao.save(booking);
        // Izoh: Amal bajariladi.
        roomDao.updateStatus(room.getId(), LookupValues.ROOM_STATUS_BOOKED);

        // Izoh: Amal bajariladi.
        saved.setGuestFullName(guest.getFullName());
        // Izoh: Amal bajariladi.
        saved.setPassportData(guest.getPassportData());
        // Izoh: Amal bajariladi.
        saved.setPhoneNumber(guest.getPhoneNumber());
        // Izoh: Amal bajariladi.
        saved.setRoomNumber(room.getRoomNumber());
        // Izoh: Amal bajariladi.
        saved.setRoomType(room.getType());
        // Izoh: Natija qaytariladi.
        return saved;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static boolean isDateRangeValid(LocalDate start, LocalDate end) {
        // Izoh: Natija qaytariladi.
        return start != null && end != null && end.isAfter(start);
    }

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static boolean dateRangesOverlap(LocalDate firstStart, LocalDate firstEnd,
                                             // Izoh: Ushbu qator kod oqimini belgilaydi.
                                             LocalDate secondStart, LocalDate secondEnd) {
        // Izoh: Shart tekshiriladi.
        if (!isDateRangeValid(firstStart, firstEnd)
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                || !isDateRangeValid(secondStart, secondEnd)) {
            // Izoh: Natija qaytariladi.
            return false;
        }
        // Izoh: Natija qaytariladi.
        return firstStart.isBefore(secondEnd) && firstEnd.isAfter(secondStart);
    }
}

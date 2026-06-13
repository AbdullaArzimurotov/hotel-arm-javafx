// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.BeforeEach;
// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.Test;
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
import com.hotel.arm.util.LanguageManager;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertEquals;
// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertFalse;
// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertThrows;
// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Izoh: Sinf yoki tuzilma e`lon qilinadi.
class BookingServiceTest {
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @BeforeEach
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void setUp() {
        // Izoh: Amal bajariladi.
        LanguageManager.changeLanguage("ru");
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void dateRangesOverlapReturnsTrueForIntersectingDates() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean result = BookingService.dateRangesOverlap(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 10),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 14),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 12),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 16)
        );

        // Izoh: Amal bajariladi.
        assertTrue(result);
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        assertFalse(BookingService.dateRangesOverlap(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 1),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 3),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 3),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 6, 5)
        ));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void bookUpdatesExistingGuestAndCreatesBooking() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeGuestDao guestDao = new FakeGuestDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeRoomDao roomDao = new FakeRoomDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeBookingDao bookingDao = new FakeBookingDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BookingService service = new BookingService(guestDao, roomDao, bookingDao);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest existing = new Guest(5, "Eski FIO", "AA1234567", "+998900000000");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        guestDao.guest = existing;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Room room = new Room(11, 401, LookupValues.ROOM_TYPE_JUNIOR, new BigDecimal("450000"), LookupValues.ROOM_STATUS_FREE);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Booking result = service.book(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                room,
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "Yangi FIO",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "AA1234567",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "+998901112233",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 7, 1),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 7, 5)
        );

        // Izoh: Amal bajariladi.
        assertEquals("Yangi FIO", guestDao.updatedGuest.getFullName());
        // Izoh: Amal bajariladi.
        assertEquals("+998901112233", guestDao.updatedGuest.getPhoneNumber());
        // Izoh: Amal bajariladi.
        assertEquals(LookupValues.BOOKING_STATUS_ACTIVE, bookingDao.savedBooking.getStatus());
        // Izoh: Amal bajariladi.
        assertEquals(LookupValues.ROOM_STATUS_BOOKED, roomDao.lastStatus);
        // Izoh: Amal bajariladi.
        assertEquals(401, result.getRoomNumber());
        // Izoh: Amal bajariladi.
        assertEquals("Yangi FIO", result.getGuestFullName());
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void bookThrowsErrorWhenRoomIsUnavailable() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeGuestDao guestDao = new FakeGuestDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeRoomDao roomDao = new FakeRoomDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeBookingDao bookingDao = new FakeBookingDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        roomDao.roomAvailable = false;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BookingService service = new BookingService(guestDao, roomDao, bookingDao);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Room room = new Room(22, 502, LookupValues.ROOM_TYPE_LUX, new BigDecimal("800000"), LookupValues.ROOM_STATUS_FREE);

        // Izoh: Sinf yoki tuzilma e`lon qilinadi.
        assertThrows(IllegalStateException.class, () -> service.book(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                room,
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "Test FIO",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "AB7654321",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "+998909999999",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 8, 2),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LocalDate.of(2026, 8, 6)
        ));
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeGuestDao extends GuestDao {
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private Guest guest;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private Guest updatedGuest;

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public Optional<Guest> findByPassport(String passportData) {
            // Izoh: Natija qaytariladi.
            return Optional.ofNullable(guest);
        }

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public Guest save(Guest newGuest) {
            // Izoh: Amal bajariladi.
            newGuest.setId(99);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.guest = newGuest;
            // Izoh: Natija qaytariladi.
            return newGuest;
        }

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public void update(Guest updated) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.updatedGuest = updated;
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.guest = updated;
        }
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeRoomDao extends RoomDao {
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private boolean roomAvailable = true;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private String lastStatus;

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public boolean isRoomAvailable(int roomId, LocalDate start, LocalDate end) {
            // Izoh: Natija qaytariladi.
            return roomAvailable;
        }

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public void updateStatus(int roomId, String status) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.lastStatus = status;
        }
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeBookingDao extends BookingDao {
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private Booking savedBooking;

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public Booking save(Booking booking) {
            // Izoh: Amal bajariladi.
            booking.setId(700);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.savedBooking = booking;
            // Izoh: Natija qaytariladi.
            return booking;
        }
    }
}

// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.BeforeEach;
// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.Test;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.BookingDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.ProvidedServiceDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.GuestDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.StayDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.RoomDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDateTime;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertEquals;
// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Izoh: Sinf yoki tuzilma e`lon qilinadi.
class StayServiceTest {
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
    void checkInReturnsUpdatedGuestAndRoom() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeBookingDao bookingDao = new FakeBookingDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeGuestDao guestDao = new FakeGuestDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeRoomDao roomDao = new FakeRoomDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeStayDao stayDao = new FakeStayDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        StayService service = new StayService(bookingDao, guestDao, roomDao, stayDao, new FakeProvidedServiceDao());

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Booking booking = new Booking();
        // Izoh: Amal bajariladi.
        booking.setId(10);
        // Izoh: Amal bajariladi.
        booking.setGuestId(2);
        // Izoh: Amal bajariladi.
        booking.setRoomId(4);
        // Izoh: Amal bajariladi.
        booking.setPassportData("AA4455667");

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        guestDao.guest = new Guest(2, "Old FIO", "AA4455667", "+998900001122");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        roomDao.room = new Room(4, 305, LookupValues.ROOM_TYPE_DOUBLE, new BigDecimal("300000"), LookupValues.ROOM_STATUS_OCCUPIED);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        stayDao.stay = newStay();

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        CheckInResult result = service.checkIn(booking, "New FIO", "AA9988776", "+998901234567");

        // Izoh: Amal bajariladi.
        assertEquals("New FIO", guestDao.updatedGuest.getFullName());
        // Izoh: Amal bajariladi.
        assertEquals("AA9988776", guestDao.updatedGuest.getPassportData());
        // Izoh: Amal bajariladi.
        assertNotNull(result.stay());
        // Izoh: Amal bajariladi.
        assertEquals(305, result.room().getRoomNumber());
        // Izoh: Amal bajariladi.
        assertEquals(booking, result.booking());
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void processCheckoutReturnsDaoValue() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeStayDao stayDao = new FakeStayDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        stayDao.checkoutTotal = new BigDecimal("980000");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        StayService service = new StayService(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                new FakeBookingDao(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                new FakeGuestDao(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                new FakeRoomDao(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                stayDao,
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                new FakeProvidedServiceDao()
        );

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BigDecimal result = service.processCheckout(15);

        // Izoh: Amal bajariladi.
        assertEquals(new BigDecimal("980000"), result);
        // Izoh: Amal bajariladi.
        assertEquals(15, stayDao.lastCheckoutStayId);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static Stay newStay() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = new Stay();
        // Izoh: Amal bajariladi.
        stay.setId(50);
        // Izoh: Amal bajariladi.
        stay.setCheckInTime(LocalDateTime.of(2026, 6, 8, 14, 30));
        // Izoh: Natija qaytariladi.
        return stay;
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeBookingDao extends BookingDao {
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeProvidedServiceDao extends ProvidedServiceDao {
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
        private Room room;

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public Optional<Room> findById(int id) {
            // Izoh: Natija qaytariladi.
            return Optional.ofNullable(room);
        }
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeStayDao extends StayDao {
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private Stay stay;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private BigDecimal checkoutTotal = BigDecimal.ZERO;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private int lastCheckoutStayId;

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public Stay checkIn(Booking booking) {
            // Izoh: Natija qaytariladi.
            return stay;
        }

        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public BigDecimal processCheckout(int stayId) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.lastCheckoutStayId = stayId;
            // Izoh: Natija qaytariladi.
            return checkoutTotal;
        }
    }
}

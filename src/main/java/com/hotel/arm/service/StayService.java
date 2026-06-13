// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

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
import com.hotel.arm.model.BillLine;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Joylashtirish va logout oqimlarini controllerlardan ajratib boshqaradi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class StayService {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final BookingDao bookingDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final GuestDao guestDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final RoomDao roomDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final StayDao stayDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final ProvidedServiceDao providedServiceDao;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public StayService() {
        // Izoh: Amal bajariladi.
        this(new BookingDao(), new GuestDao(), new RoomDao(), new StayDao(), new ProvidedServiceDao());
    }

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public StayService(BookingDao bookingDao, GuestDao guestDao, RoomDao roomDao,
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        StayDao stayDao, ProvidedServiceDao providedServiceDao) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.bookingDao = bookingDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.guestDao = guestDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.roomDao = roomDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.stayDao = stayDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.providedServiceDao = providedServiceDao;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> findActiveBookings() {
        // Izoh: Natija qaytariladi.
        return bookingDao.findActiveBookings();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> findActiveBookingsByPassport(String passport) {
        // Izoh: Natija qaytariladi.
        return bookingDao.findActiveBookingsByPassport(passport);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public CheckInResult checkIn(Booking booking, String fullName, String passport, String phone) {
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        guestDao.findByPassport(booking.getPassportData()).ifPresent(guest -> {
            // Izoh: Amal bajariladi.
            guest.setFullName(fullName);
            // Izoh: Amal bajariladi.
            guest.setPassportData(passport);
            // Izoh: Amal bajariladi.
            guest.setPhoneNumber(phone);
            // Izoh: Amal bajariladi.
            guestDao.update(guest);
        });

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = stayDao.checkIn(booking);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest guest = guestDao.findByPassport(passport).orElse(null);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Room room = roomDao.findById(booking.getRoomId()).orElse(null);
        // Izoh: Natija qaytariladi.
        return new CheckInResult(stay, guest, room, booking);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Stay> findActiveStays() {
        // Izoh: Natija qaytariladi.
        return stayDao.findActiveStays();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Stay> checkoutHistory(String searchText, LocalDate start, LocalDate end) {
        // Izoh: Natija qaytariladi.
        return stayDao.checkoutHistory(searchText, start, end);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BigDecimal processCheckout(int stayId) {
        // Izoh: Natija qaytariladi.
        return stayDao.processCheckout(stayId);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<BillLine> billLines(int stayId) {
        // Izoh: Natija qaytariladi.
        return providedServiceDao.billLines(stayId);
    }
}

// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;

// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Connection;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Date;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.PreparedStatement;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.ResultSet;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.SQLException;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Statement;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Booking yozuvlari bilan ishlovchi DAO sinfi.
 * Faol bronlarni ko'rish, yaratish va holatini o'zgartirish imkonini beradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class BookingDao extends BaseDao {
    /**
     * Yangi booking yozuvini yaratadi.
     *
     * @param booking booking ma'lumotlari
     * @return saved booking
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Booking save(Booking booking) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                INSERT INTO bookings (id_guest, id_room, start_date, end_date, status)
                VALUES (?, ?, ?, ?, ?)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Izoh: Amal bajariladi.
                statement.setInt(1, booking.getGuestId());
                // Izoh: Amal bajariladi.
                statement.setInt(2, booking.getRoomId());
                // Izoh: Amal bajariladi.
                statement.setDate(3, Date.valueOf(booking.getStartDate()));
                // Izoh: Amal bajariladi.
                statement.setDate(4, Date.valueOf(booking.getEndDate()));
                // Izoh: Amal bajariladi.
                statement.setString(5, booking.getStatus());
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Xavfli amal bajarishga tayyorlanadi.
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    // Izoh: Shart tekshiriladi.
                    if (keys.next()) {
                        // Izoh: Amal bajariladi.
                        booking.setId(keys.getInt(1));
                    }
                }
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "bookings", "INSERT", "Booking yaratildi, id=" + booking.getId());
                // Izoh: Amal bajariladi.
                connection.commit();
                // Izoh: Natija qaytariladi.
                return booking;
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            } catch (SQLException error) {
                // Izoh: Amal bajariladi.
                connection.rollback();
                // Izoh: Xato yuqoriga uzatiladi.
                throw error;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Barcha faol bronlarni qaytaradi.
     *
     * @return faol bookings
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> findActiveBookings() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = baseSelect() + " WHERE b.status = ? ORDER BY b.start_date";
        // Izoh: Natija qaytariladi.
        return readBookings(sql, LookupValues.BOOKING_STATUS_ACTIVE);
    }

    /**
     * Faol bronlarni pasport bo'yicha qidiradi.
     *
     * @param passportData pasport ma'lumoti
     * @return faol bookings
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> findActiveBookingsByPassport(String passportData) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = baseSelect() + """
                WHERE b.status = ?
                  AND g.passport_data = ?
                ORDER BY b.start_date
                """;
        // Izoh: Natija qaytariladi.
        return readBookings(sql, LookupValues.BOOKING_STATUS_ACTIVE, passportData);
    }

    /**
     * Booking tarixini text va status bo'yicha filtrlaydi.
     *
     * @param searchText FIO, pasport yoki room raqami
     * @param status booking status
     * @return bookings ro'yxati
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Booking> findHistory(String searchText, String status) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        StringBuilder sql = new StringBuilder(baseSelect()).append(" WHERE 1=1");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<String> parameters = new ArrayList<>();

        // Izoh: Shart tekshiriladi.
        if (status != null && !status.isBlank()) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            sql.append(" AND b.status = ?");
            // Izoh: Amal bajariladi.
            parameters.add(status);
        }
        // Izoh: Shart tekshiriladi.
        if (searchText != null && !searchText.isBlank()) {
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            sql.append("""
                     AND (
                        LOWER(g.full_name) LIKE LOWER(?)
                        OR LOWER(g.passport_data) LIKE LOWER(?)
                        OR CAST(r.room_number AS TEXT) LIKE ?
                     )
                    """);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            String pattern = "%" + searchText.trim() + "%";
            // Izoh: Amal bajariladi.
            parameters.add(pattern);
            // Izoh: Amal bajariladi.
            parameters.add(pattern);
            // Izoh: Amal bajariladi.
            parameters.add(pattern);
        }
        // Izoh: Amal bajariladi.
        sql.append(" ORDER BY b.start_date DESC");
        // Izoh: Natija qaytariladi.
        return readBookings(sql.toString(), parameters.toArray(String[]::new));
    }

    /**
     * Booking holatini yangilaydi.
     *
     * @param bookingId booking identifikatori
     * @param status yangi status
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void updateStatus(int bookingId, String status) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "UPDATE bookings SET status = ? WHERE id_booking = ?";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setString(1, status);
                // Izoh: Amal bajariladi.
                statement.setInt(2, bookingId);
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "bookings", "UPDATE", "Booking status updated, id=" + bookingId);
                // Izoh: Amal bajariladi.
                connection.commit();
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            } catch (SQLException error) {
                // Izoh: Amal bajariladi.
                connection.rollback();
                // Izoh: Xato yuqoriga uzatiladi.
                throw error;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private List<Booking> readBookings(String sql, String... parameters) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Takrorlash jarayoni boshlanadi.
            for (int i = 0; i < parameters.length; i++) {
                // Izoh: Amal bajariladi.
                statement.setString(i + 1, parameters[i]);
            }
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                List<Booking> bookings = new ArrayList<>();
                // Izoh: Takrorlash jarayoni boshlanadi.
                while (result.next()) {
                    // Izoh: Amal bajariladi.
                    bookings.add(createBooking(result));
                }
                // Izoh: Natija qaytariladi.
                return bookings;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private String baseSelect() {
        // Izoh: Natija qaytariladi.
        return """
                SELECT b.id_booking, b.id_guest, b.id_room, b.start_date, b.end_date, b.status,
                       g.full_name, g.passport_data, g.phone_number, r.room_number, r.type
                FROM bookings b
                JOIN guests g ON g.id_guest = b.id_guest
                JOIN rooms r ON r.id_room = b.id_room
                """;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private Booking createBooking(ResultSet result) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Booking booking = new Booking();
        // Izoh: Amal bajariladi.
        booking.setId(result.getInt("id_booking"));
        // Izoh: Amal bajariladi.
        booking.setGuestId(result.getInt("id_guest"));
        // Izoh: Amal bajariladi.
        booking.setRoomId(result.getInt("id_room"));
        // Izoh: Amal bajariladi.
        booking.setStartDate(result.getDate("start_date").toLocalDate());
        // Izoh: Amal bajariladi.
        booking.setEndDate(result.getDate("end_date").toLocalDate());
        // Izoh: Amal bajariladi.
        booking.setStatus(result.getString("status"));
        // Izoh: Amal bajariladi.
        booking.setGuestFullName(result.getString("full_name"));
        // Izoh: Amal bajariladi.
        booking.setPassportData(result.getString("passport_data"));
        // Izoh: Amal bajariladi.
        booking.setPhoneNumber(result.getString("phone_number"));
        // Izoh: Amal bajariladi.
        booking.setRoomNumber(result.getInt("room_number"));
        // Izoh: Amal bajariladi.
        booking.setRoomType(result.getString("type"));
        // Izoh: Natija qaytariladi.
        return booking;
    }
}

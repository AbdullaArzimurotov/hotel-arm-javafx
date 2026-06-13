// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;

// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Connection;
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
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

/**
 * Mehmonlar jadvali bilan ishlovchi DAO sinfi.
 * Mehmonlarni qo'shish, o'zgartirish, o'chirish va search metodlari existing.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class GuestDao extends BaseDao {
    /**
     * Barcha mehmonlarni ro'yxat sifatida qaytaradi.
     *
     * @return guests ro'yxati
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Guest> findAll() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = baseSelect() + " ORDER BY g.full_name";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql);
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             ResultSet result = statement.executeQuery()) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            List<Guest> guests = new ArrayList<>();
            // Izoh: Takrorlash jarayoni boshlanadi.
            while (result.next()) {
                // Izoh: Amal bajariladi.
                guests.add(createGuest(result));
            }
            // Izoh: Natija qaytariladi.
            return guests;
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Mehmonni pasport ma'lumoti bo'yicha qidiradi.
     *
     * @param passportData pasport ma'lumoti
     * @return topilgan guest
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Optional<Guest> findByPassport(String passportData) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                %s
                WHERE g.passport_data = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql.formatted(baseSelect()))) {
            // Izoh: Amal bajariladi.
            statement.setString(1, passportData);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Shart tekshiriladi.
                if (result.next()) {
                    // Izoh: Natija qaytariladi.
                    return Optional.of(createGuest(result));
                }
                // Izoh: Natija qaytariladi.
                return Optional.empty();
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Mehmonlarni text bo'yicha qidiradi.
     *
     * @param text searchText matni
     * @return searchText natijasi
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Guest> search(String text) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                %s
                WHERE LOWER(g.full_name) LIKE LOWER(?)
                   OR LOWER(g.passport_data) LIKE LOWER(?)
                   OR COALESCE(g.phone_number, '') LIKE ?
                ORDER BY g.full_name
                """;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String pattern = "%" + text + "%";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql.formatted(baseSelect()))) {
            // Izoh: Amal bajariladi.
            statement.setString(1, pattern);
            // Izoh: Amal bajariladi.
            statement.setString(2, pattern);
            // Izoh: Amal bajariladi.
            statement.setString(3, pattern);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                List<Guest> guests = new ArrayList<>();
                // Izoh: Takrorlash jarayoni boshlanadi.
                while (result.next()) {
                    // Izoh: Amal bajariladi.
                    guests.add(createGuest(result));
                }
                // Izoh: Natija qaytariladi.
                return guests;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Yangi mehmonni bazaga qo'shadi.
     *
     * @param guest yangi guest
     * @return saved guest
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Guest save(Guest guest) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                INSERT INTO guests (full_name, passport_data, phone_number)
                VALUES (?, ?, ?)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Izoh: Amal bajariladi.
                statement.setString(1, guest.getFullName());
                // Izoh: Amal bajariladi.
                statement.setString(2, guest.getPassportData());
                // Izoh: Amal bajariladi.
                statement.setString(3, guest.getPhoneNumber());
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Xavfli amal bajarishga tayyorlanadi.
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    // Izoh: Shart tekshiriladi.
                    if (keys.next()) {
                        // Izoh: Amal bajariladi.
                        guest.setId(keys.getInt(1));
                    }
                }
                // Izoh: Amal bajariladi.
                writeAudit(connection, "guests", "INSERT", "Guest qo'shildi: " + guest.getFullName());
                // Izoh: Amal bajariladi.
                connection.commit();
                // Izoh: Natija qaytariladi.
                return guest;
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
     * Mavjud guest ma'lumotlarini yangilaydi.
     *
     * @param guest updated guest
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void update(Guest guest) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                UPDATE guests
                SET full_name = ?, passport_data = ?, phone_number = ?
                WHERE id_guest = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setString(1, guest.getFullName());
                // Izoh: Amal bajariladi.
                statement.setString(2, guest.getPassportData());
                // Izoh: Amal bajariladi.
                statement.setString(3, guest.getPhoneNumber());
                // Izoh: Amal bajariladi.
                statement.setInt(4, guest.getId());
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Amal bajariladi.
                writeAudit(connection, "guests", "UPDATE", "Guest updated: " + guest.getFullName());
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

    /**
     * Mehmonni bazadan o'chiradi.
     *
     * @param id guest identifikatori
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void delete(int id) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "DELETE FROM guests WHERE id_guest = ?";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setInt(1, id);
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "guests", "DELETE", "Guest o'chirildi, id=" + id);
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
    private String baseSelect() {
        // Izoh: Natija qaytariladi.
        return """
                SELECT g.id_guest, g.full_name, g.passport_data, g.phone_number,
                       COALESCE(active_stay.room_number::text, active_booking.room_number::text, '—') AS room_number,
                       COALESCE(active_stay.room_type, active_booking.room_type, '—') AS room_type,
                       COALESCE(active_stay.room_status, active_booking.room_status, '—') AS room_status
                FROM guests g
                LEFT JOIN LATERAL (
                    SELECT r.room_number, r.type AS room_type, r.status AS room_status
                    FROM stays s
                    JOIN rooms r ON r.id_room = s.id_room
                    WHERE s.id_guest = g.id_guest
                      AND s.check_out_date IS NULL
                    ORDER BY s.check_in_date DESC
                    LIMIT 1
                ) active_stay ON TRUE
                LEFT JOIN LATERAL (
                    SELECT r.room_number, r.type AS room_type, r.status AS room_status
                    FROM bookings b
                    JOIN rooms r ON r.id_room = b.id_room
                    WHERE b.id_guest = g.id_guest
                      AND b.status = '%s'
                    ORDER BY b.start_date
                    LIMIT 1
                ) active_booking ON TRUE
                """.formatted(LookupValues.BOOKING_STATUS_ACTIVE);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private Guest createGuest(ResultSet result) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest guest = new Guest(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getInt("id_guest"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("full_name"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("passport_data"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("phone_number")
        );
        // Izoh: Amal bajariladi.
        guest.setRoomNumber(result.getString("room_number"));
        // Izoh: Amal bajariladi.
        guest.setRoomType(result.getString("room_type"));
        // Izoh: Amal bajariladi.
        guest.setRoomStatus(result.getString("room_status"));
        // Izoh: Natija qaytariladi.
        return guest;
    }
}

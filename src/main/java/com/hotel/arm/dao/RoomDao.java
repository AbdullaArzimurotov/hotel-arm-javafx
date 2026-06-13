// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;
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
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

/**
 * Xonalar jadvali va bo'sh room search funksiyasi bilan ishlaydi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class RoomDao extends BaseDao {
    /**
     * Barcha xonalarni qaytaradi.
     *
     * @return rooms ro'yxati
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Room> findAll() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = baseSelect() + " ORDER BY r.room_number";
        // Izoh: Natija qaytariladi.
        return readRooms(sql, null);
    }

    /**
     * Xonalarni status bo'yicha qaytaradi.
     *
     * @param status room status
     * @return rooms ro'yxati
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Room> findByStatus(String status) {
        // Izoh: Shart tekshiriladi.
        if (status == null || status.isBlank()) {
            // Izoh: Natija qaytariladi.
            return findAll();
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                %s
                WHERE r.status = ?
                ORDER BY r.room_number
                """;
        // Izoh: Natija qaytariladi.
        return readRooms(sql.formatted(baseSelect()), status);
    }

    /**
     * Xonani identifikator bo'yicha topadi.
     *
     * @param id room identifikatori
     * @return topilgan room
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Optional<Room> findById(int id) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                %s
                WHERE r.id_room = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql.formatted(baseSelect()))) {
            // Izoh: Amal bajariladi.
            statement.setInt(1, id);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Shart tekshiriladi.
                if (result.next()) {
                    // Izoh: Natija qaytariladi.
                    return Optional.of(createRoom(result));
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
     * PostgreSQL funksiyasi orqali sanalar oralig'ida bo'sh xonalarni topadi.
     *
     * @param start start sanasi
     * @param end end sanasi
     * @param type room type
     * @return bo'sh rooms ro'yxati
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Room> findAvailableRooms(LocalDate start, LocalDate end, String type) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT id_room, room_number, type, price_per_day, '%s' AS status, '' AS guest_info, '' AS guest_period
                FROM find_available_rooms(?, ?, ?)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql.formatted(LookupValues.ROOM_STATUS_FREE))) {
            // Izoh: Amal bajariladi.
            statement.setDate(1, Date.valueOf(start));
            // Izoh: Amal bajariladi.
            statement.setDate(2, Date.valueOf(end));
            // Izoh: Amal bajariladi.
            statement.setString(3, type);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                List<Room> rooms = new ArrayList<>();
                // Izoh: Takrorlash jarayoni boshlanadi.
                while (result.next()) {
                    // Izoh: Amal bajariladi.
                    rooms.add(createRoom(result));
                }
                // Izoh: Natija qaytariladi.
                return rooms;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Berilgan room sanalar oralig'ida bo'shligini tekshiradi.
     *
     * @param roomId room identifikatori
     * @param start start sanasi
     * @param end end sanasi
     * @return room bo'sh bo'lsa true
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public boolean isRoomAvailable(int roomId, LocalDate start, LocalDate end) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT COUNT(*) AS quantity
                FROM (
                    SELECT id_booking
                    FROM bookings
                    WHERE id_room = ?
                      AND status = ?
                      AND start_date < ?
                      AND end_date > ?
                    UNION ALL
                    SELECT id_stay
                    FROM stays
                    WHERE id_room = ?
                      AND check_out_date IS NULL
                ) reserved_items
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setInt(1, roomId);
            // Izoh: Amal bajariladi.
            statement.setString(2, LookupValues.BOOKING_STATUS_ACTIVE);
            // Izoh: Amal bajariladi.
            statement.setDate(3, Date.valueOf(end));
            // Izoh: Amal bajariladi.
            statement.setDate(4, Date.valueOf(start));
            // Izoh: Amal bajariladi.
            statement.setInt(5, roomId);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Natija qaytariladi.
                return result.next() && result.getInt("quantity") == 0;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Room holatini yangilaydi.
     *
     * @param roomId room identifikatori
     * @param status yangi status
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void updateStatus(int roomId, String status) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "UPDATE rooms SET status = ? WHERE id_room = ?";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setString(1, status);
                // Izoh: Amal bajariladi.
                statement.setInt(2, roomId);
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "rooms", "UPDATE", "Room status updated, id=" + roomId + ", status=" + status);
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
    private List<Room> readRooms(String sql, String parameter) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Shart tekshiriladi.
            if (parameter != null) {
                // Izoh: Amal bajariladi.
                statement.setString(1, parameter);
            }
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                List<Room> rooms = new ArrayList<>();
                // Izoh: Takrorlash jarayoni boshlanadi.
                while (result.next()) {
                    // Izoh: Amal bajariladi.
                    rooms.add(createRoom(result));
                }
                // Izoh: Natija qaytariladi.
                return rooms;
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
                SELECT r.id_room, r.room_number, r.type, r.price_per_day, r.status,
                       CASE
                           WHEN staying_guest.full_name IS NOT NULL THEN staying_guest.full_name
                           WHEN booking_guest.full_name IS NOT NULL THEN CONCAT(
                                   booking_guest.full_name,
                                   ' (',
                                   TO_CHAR(active_booking.start_date, 'DD.MM.YYYY'),
                                   ' - ',
                                   TO_CHAR(active_booking.end_date, 'DD.MM.YYYY'),
                                   ')'
                           )
                           ELSE '—'
                       END AS guest_info,
                       CASE
                           WHEN active_stay.check_in_date IS NOT NULL THEN TO_CHAR(active_stay.check_in_date, 'DD.MM.YYYY HH24:MI')
                           WHEN active_booking.start_date IS NOT NULL THEN CONCAT(
                                   TO_CHAR(active_booking.start_date, 'DD.MM.YYYY'),
                                   ' - ',
                                   TO_CHAR(active_booking.end_date, 'DD.MM.YYYY')
                           )
                           ELSE '—'
                       END AS guest_period
                FROM rooms r
                LEFT JOIN LATERAL (
                    SELECT s.id_guest, s.check_in_date
                    FROM stays s
                    WHERE s.id_room = r.id_room
                      AND s.check_out_date IS NULL
                    ORDER BY s.check_in_date DESC
                    LIMIT 1
                ) active_stay ON TRUE
                LEFT JOIN guests staying_guest ON staying_guest.id_guest = active_stay.id_guest
                LEFT JOIN LATERAL (
                    SELECT b.id_guest, b.start_date, b.end_date
                    FROM bookings b
                    WHERE b.id_room = r.id_room
                      AND b.status = '%s'
                    ORDER BY b.start_date
                    LIMIT 1
                ) active_booking ON TRUE
                LEFT JOIN guests booking_guest ON booking_guest.id_guest = active_booking.id_guest
                """.formatted(LookupValues.BOOKING_STATUS_ACTIVE);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private Room createRoom(ResultSet result) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Room room = new Room(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getInt("id_room"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getInt("room_number"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("type"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getBigDecimal("price_per_day"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("status")
        );
        // Izoh: Amal bajariladi.
        room.setLinkedGuest(result.getString("guest_info"));
        // Izoh: Amal bajariladi.
        room.setLinkedPeriod(result.getString("guest_period"));
        // Izoh: Natija qaytariladi.
        return room;
    }
}

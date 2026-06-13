// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.BillLine;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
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
import java.sql.Timestamp;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Yashash yozuvlari bilan ishlovchi DAO sinfi.
 * Mehmonni checkIn, faol yashashlarni ko'rish va chiqishni rasmiylashtirishni bajaradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class StayDao extends BaseDao {
    /**
     * Faol booking asosida mehmonni xonaga joylashtiradi.
     *
     * @param booking faol booking yozuvi
     * @return created stayCharge yozuvi
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public Stay checkIn(Booking booking) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String staySql = "INSERT INTO stays (id_guest, id_room) VALUES (?, ?)";
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String roomSql = "UPDATE rooms SET status = ? WHERE id_room = ?";
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String bookingSql = "UPDATE bookings SET status = ? WHERE id_booking = ?";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement stayStatement = connection.prepareStatement(staySql, Statement.RETURN_GENERATED_KEYS);
                 // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                 PreparedStatement roomStatement = connection.prepareStatement(roomSql);
                 // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                 PreparedStatement bookingStatement = connection.prepareStatement(bookingSql)) {
                // Izoh: Amal bajariladi.
                stayStatement.setInt(1, booking.getGuestId());
                // Izoh: Amal bajariladi.
                stayStatement.setInt(2, booking.getRoomId());
                // Izoh: Amal bajariladi.
                stayStatement.executeUpdate();

                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                Stay stay = new Stay();
                // Izoh: Xavfli amal bajarishga tayyorlanadi.
                try (ResultSet keys = stayStatement.getGeneratedKeys()) {
                    // Izoh: Shart tekshiriladi.
                    if (keys.next()) {
                        // Izoh: Amal bajariladi.
                        stay.setId(keys.getInt(1));
                    }
                }

                // Izoh: Amal bajariladi.
                roomStatement.setString(1, LookupValues.ROOM_STATUS_OCCUPIED);
                // Izoh: Amal bajariladi.
                roomStatement.setInt(2, booking.getRoomId());
                // Izoh: Amal bajariladi.
                roomStatement.executeUpdate();

                // Izoh: Amal bajariladi.
                bookingStatement.setString(1, LookupValues.BOOKING_STATUS_DONE);
                // Izoh: Amal bajariladi.
                bookingStatement.setInt(2, booking.getId());
                // Izoh: Amal bajariladi.
                bookingStatement.executeUpdate();

                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "stays", "INSERT", "Guest joylashtirildi, stay id=" + stay.getId());
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "rooms", "UPDATE", "Room band qilindi, id=" + booking.getRoomId());
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "bookings", "UPDATE", "Booking bajarildi, id=" + booking.getId());

                // Izoh: Amal bajariladi.
                connection.commit();
                // Izoh: Natija qaytariladi.
                return findStayById(connection, stay.getId());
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
     * Faol stayCharge yozuvlarini qaytaradi.
     *
     * @return faol yashashlar
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Stay> findActiveStays() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = baseSelect() + " WHERE s.check_out_date IS NULL ORDER BY s.check_in_date DESC";
        // Izoh: Natija qaytariladi.
        return readStays(sql);
    }

    /**
     * Chiqib ketgan guests tarixini qaytaradi.
     *
     * @param searchText FIO, pasport yoki room raqami
     * @param start logout sanasining pastki chegarasi
     * @param end logout sanasining yuqori chegarasi
     * @return findHistory yozuvlari
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<Stay> checkoutHistory(String searchText, LocalDate start, LocalDate end) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        StringBuilder sql = new StringBuilder(baseSelect())
                // Izoh: Amal bajariladi.
                .append(" WHERE s.check_out_date IS NOT NULL");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<Object> parameters = new ArrayList<>();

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
        // Izoh: Shart tekshiriladi.
        if (start != null) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            sql.append(" AND s.check_out_date >= ?");
            // Izoh: Amal bajariladi.
            parameters.add(Timestamp.valueOf(start.atStartOfDay()));
        }
        // Izoh: Shart tekshiriladi.
        if (end != null) {
            // Izoh: Amal bajariladi.
            sql.append(" AND s.check_out_date < ?");
            // Izoh: Amal bajariladi.
            parameters.add(Timestamp.valueOf(end.plusDays(1).atStartOfDay()));
        }

        // Izoh: Amal bajariladi.
        sql.append(" ORDER BY s.check_out_date DESC");
        // Izoh: Natija qaytariladi.
        return readStays(sql.toString(), parameters.toArray());
    }

    /**
     * Yashash uchun asosiy price qatorini hisoblaydi.
     *
     * @param stayId stayCharge identifikatori
     * @return stayCharge hisob qatori
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BillLine stayBillLine(int stayId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT GREATEST(1, CEIL(EXTRACT(EPOCH FROM (COALESCE(s.check_out_date, NOW()) - s.check_in_date)) / 86400.0)::INT) AS days,
                       r.price_per_day,
                       GREATEST(1, CEIL(EXTRACT(EPOCH FROM (COALESCE(s.check_out_date, NOW()) - s.check_in_date)) / 86400.0)::INT) * r.price_per_day AS total
                FROM stays s
                JOIN rooms r ON r.id_room = s.id_room
                WHERE s.id_stay = ?
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setInt(1, stayId);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Shart tekshiriladi.
                if (result.next()) {
                    // Izoh: Natija qaytariladi.
                    return new BillLine(
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            "Yashash",
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getInt("days"),
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getBigDecimal("price_per_day"),
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getBigDecimal("total")
                    );
                }
                // Izoh: Natija qaytariladi.
                return new BillLine("Yashash", 0, BigDecimal.ZERO, BigDecimal.ZERO);
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * PostgreSQL funksiyasi orqali chiqishni rasmiylashtiradi.
     *
     * @param stayId stayCharge identifikatori
     * @return yakuniy summa
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BigDecimal processCheckout(int stayId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "SELECT process_checkout(?) AS total";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setInt(1, stayId);
                // Izoh: Amal bajariladi.
                BigDecimal total;
                // Izoh: Xavfli amal bajarishga tayyorlanadi.
                try (ResultSet result = statement.executeQuery()) {
                    // Izoh: Amal bajariladi.
                    result.next();
                    // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                    total = result.getBigDecimal("total");
                }
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "stays", "UPDATE", "Checkout processed, id=" + stayId);
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                writeAudit(connection, "rooms", "UPDATE", "Chiqishdan so'ng room bo'shatildi, stay id=" + stayId);
                // Izoh: Amal bajariladi.
                connection.commit();
                // Izoh: Natija qaytariladi.
                return total;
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
    private Stay findStayById(Connection connection, int stayId) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = baseSelect() + " WHERE s.id_stay = ?";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setInt(1, stayId);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Shart tekshiriladi.
                if (result.next()) {
                    // Izoh: Natija qaytariladi.
                    return createStay(result);
                }
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                Stay stay = new Stay();
                // Izoh: Amal bajariladi.
                stay.setId(stayId);
                // Izoh: Natija qaytariladi.
                return stay;
            }
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private String baseSelect() {
        // Izoh: Natija qaytariladi.
        return """
                SELECT s.id_stay, s.id_guest, s.id_room, s.check_in_date, s.check_out_date, s.total_cost,
                       g.full_name, g.passport_data, r.room_number, r.type, r.price_per_day
                FROM stays s
                JOIN guests g ON g.id_guest = s.id_guest
                JOIN rooms r ON r.id_room = s.id_room
                """;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private List<Stay> readStays(String sql, Object... parameters) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Takrorlash jarayoni boshlanadi.
            for (int i = 0; i < parameters.length; i++) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                Object parameter = parameters[i];
                // Izoh: Shart tekshiriladi.
                if (parameter instanceof Timestamp time) {
                    // Izoh: Amal bajariladi.
                    statement.setTimestamp(i + 1, time);
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                } else {
                    // Izoh: Amal bajariladi.
                    statement.setString(i + 1, String.valueOf(parameter));
                }
            }
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                List<Stay> stays = new ArrayList<>();
                // Izoh: Takrorlash jarayoni boshlanadi.
                while (result.next()) {
                    // Izoh: Amal bajariladi.
                    stays.add(createStay(result));
                }
                // Izoh: Natija qaytariladi.
                return stays;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private Stay createStay(ResultSet result) throws SQLException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = new Stay();
        // Izoh: Amal bajariladi.
        stay.setId(result.getInt("id_stay"));
        // Izoh: Amal bajariladi.
        stay.setGuestId(result.getInt("id_guest"));
        // Izoh: Amal bajariladi.
        stay.setRoomId(result.getInt("id_room"));
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Timestamp checkInTimestamp = result.getTimestamp("check_in_date");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Timestamp logout = result.getTimestamp("check_out_date");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        stay.setCheckInTime(checkInTimestamp == null ? null : checkInTimestamp.toLocalDateTime());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        stay.setCheckOutTime(logout == null ? null : logout.toLocalDateTime());
        // Izoh: Amal bajariladi.
        stay.setTotalCost(result.getBigDecimal("total_cost"));
        // Izoh: Amal bajariladi.
        stay.setGuestFullName(result.getString("full_name"));
        // Izoh: Amal bajariladi.
        stay.setPassportData(result.getString("passport_data"));
        // Izoh: Amal bajariladi.
        stay.setRoomNumber(result.getInt("room_number"));
        // Izoh: Amal bajariladi.
        stay.setRoomType(result.getString("type"));
        // Izoh: Amal bajariladi.
        stay.setDailyPrice(result.getBigDecimal("price_per_day"));
        // Izoh: Natija qaytariladi.
        return stay;
    }
}

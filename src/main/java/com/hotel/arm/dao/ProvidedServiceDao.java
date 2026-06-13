// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.BillLine;

// Izoh: Kerakli kutubxona ulanadi.
import java.sql.Connection;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.PreparedStatement;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.ResultSet;
// Izoh: Kerakli kutubxona ulanadi.
import java.sql.SQLException;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Guest hisobiga qo'shilgan services bilan ishlovchi DAO sinfi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class ProvidedServiceDao extends BaseDao {
    /**
     * Yashash hisobiga serviceItem qo'shadi.
     *
     * @param stayId stayCharge identifikatori
     * @param serviceId serviceItem identifikatori
     * @param quantity serviceItem miqdori
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void save(int stayId, int serviceId, int quantity) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                INSERT INTO provided_services (id_stay, id_service, quantity)
                VALUES (?, ?, ?)
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setInt(1, stayId);
                // Izoh: Amal bajariladi.
                statement.setInt(2, serviceId);
                // Izoh: Amal bajariladi.
                statement.setInt(3, quantity);
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                writeAudit(connection, "provided_services", "INSERT",
                        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                        "Hisobga serviceItem qo'shildi, stay id=" + stayId + ", serviceItem id=" + serviceId);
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
     * Yashash yozuvi bo'yicha serviceItem hisob qatorlarini qaytaradi.
     *
     * @param stayId stayCharge identifikatori
     * @return hisob qatorlari
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<BillLine> billLines(int stayId) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = """
                SELECT xs.service_name, k.quantity, xs.price, xs.price * k.quantity AS total
                FROM provided_services k
                JOIN services xs ON xs.id_service = k.id_service
                WHERE k.id_stay = ?
                ORDER BY xs.service_name
                """;
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql)) {
            // Izoh: Amal bajariladi.
            statement.setInt(1, stayId);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (ResultSet result = statement.executeQuery()) {
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                List<BillLine> lines = new ArrayList<>();
                // Izoh: Takrorlash jarayoni boshlanadi.
                while (result.next()) {
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    lines.add(new BillLine(
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getString("service_name"),
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getInt("quantity"),
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getBigDecimal("price"),
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            result.getBigDecimal("total")
                    ));
                }
                // Izoh: Natija qaytariladi.
                return lines;
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }
}

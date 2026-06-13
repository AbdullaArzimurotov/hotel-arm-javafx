// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.dao;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.ServiceItem;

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

/**
 * Xizmatlar jadvali bilan ishlovchi DAO sinfi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class ServiceItemDao extends BaseDao {
    /**
     * Barcha xizmatlarni qaytaradi.
     *
     * @return services ro'yxati
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public List<ServiceItem> findAll() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "SELECT id_service, service_name, price FROM services ORDER BY service_name";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection();
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             PreparedStatement statement = connection.prepareStatement(sql);
             // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
             ResultSet result = statement.executeQuery()) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            List<ServiceItem> services = new ArrayList<>();
            // Izoh: Takrorlash jarayoni boshlanadi.
            while (result.next()) {
                // Izoh: Amal bajariladi.
                services.add(createServiceItem(result));
            }
            // Izoh: Natija qaytariladi.
            return services;
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (SQLException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw convertError(error);
        }
    }

    /**
     * Yangi xizmatni saqlaydi.
     *
     * @param serviceItem serviceItem ma'lumotlari
     * @return saved serviceItem
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public ServiceItem save(ServiceItem serviceItem) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "INSERT INTO services (service_name, price) VALUES (?, ?)";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                // Izoh: Amal bajariladi.
                statement.setString(1, serviceItem.getServiceName());
                // Izoh: Amal bajariladi.
                statement.setBigDecimal(2, serviceItem.getPrice());
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Xavfli amal bajarishga tayyorlanadi.
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    // Izoh: Shart tekshiriladi.
                    if (keys.next()) {
                        // Izoh: Amal bajariladi.
                        serviceItem.setId(keys.getInt(1));
                    }
                }
                // Izoh: Amal bajariladi.
                writeAudit(connection, "services", "INSERT", "ServiceItem qo'shildi: " + serviceItem.getServiceName());
                // Izoh: Amal bajariladi.
                connection.commit();
                // Izoh: Natija qaytariladi.
                return serviceItem;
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
     * Xizmatni yangilaydi.
     *
     * @param serviceItem updated serviceItem
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void update(ServiceItem serviceItem) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "UPDATE services SET service_name = ?, price = ? WHERE id_service = ?";
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try (Connection connection = getConnection()) {
            // Izoh: Amal bajariladi.
            connection.setAutoCommit(false);
            // Izoh: Xavfli amal bajarishga tayyorlanadi.
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                // Izoh: Amal bajariladi.
                statement.setString(1, serviceItem.getServiceName());
                // Izoh: Amal bajariladi.
                statement.setBigDecimal(2, serviceItem.getPrice());
                // Izoh: Amal bajariladi.
                statement.setInt(3, serviceItem.getId());
                // Izoh: Amal bajariladi.
                statement.executeUpdate();
                // Izoh: Amal bajariladi.
                writeAudit(connection, "services", "UPDATE", "Service item updated: " + serviceItem.getServiceName());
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
     * Xizmatni o'chiradi.
     *
     * @param id serviceItem identifikatori
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void delete(int id) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String sql = "DELETE FROM services WHERE id_service = ?";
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
                writeAudit(connection, "services", "DELETE", "ServiceItem o'chirildi, id=" + id);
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
    private ServiceItem createServiceItem(ResultSet result) throws SQLException {
        // Izoh: Natija qaytariladi.
        return new ServiceItem(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getInt("id_service"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getString("service_name"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                result.getBigDecimal("price")
        );
    }
}

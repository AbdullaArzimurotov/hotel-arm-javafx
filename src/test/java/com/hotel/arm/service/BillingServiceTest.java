// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.BeforeEach;
// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.Test;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.ProvidedServiceDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.StayDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.BillLine;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertEquals;

// Izoh: Sinf yoki tuzilma e`lon qilinadi.
class BillingServiceTest {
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
    void prepareBillCombinesStayAndServicesIntoOneTable() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeStayDao stayDao = new FakeStayDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FakeProvidedServiceDao serviceItemDao = new FakeProvidedServiceDao();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BillingService service = new BillingService(stayDao, serviceItemDao);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = new Stay();
        // Izoh: Amal bajariladi.
        stay.setId(5);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BillingResult result = service.prepareBill(stay);

        // Izoh: Amal bajariladi.
        assertEquals(LanguageManager.text("bill.stay"), result.lines().get(0).getName());
        // Izoh: Amal bajariladi.
        assertEquals(new BigDecimal("365000"), result.total());
        // Izoh: Amal bajariladi.
        assertEquals(3, result.lines().size());
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void calculateTotalReturnsZeroForEmptyList() {
        // Izoh: Amal bajariladi.
        assertEquals(BigDecimal.ZERO, BillingService.calculateTotal(List.of()));
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeStayDao extends StayDao {
        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public BillLine stayBillLine(int stayId) {
            // Izoh: Natija qaytariladi.
            return new BillLine("Yashash", 2, new BigDecimal("150000"), new BigDecimal("300000"));
        }
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private static final class FakeProvidedServiceDao extends ProvidedServiceDao {
        // Izoh: Annotatsiya bog`lanishni belgilaydi.
        @Override
        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public List<BillLine> billLines(int stayId) {
            // Izoh: Natija qaytariladi.
            return List.of(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    new BillLine("Mini-bar", 1, new BigDecimal("25000"), new BigDecimal("25000")),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    new BillLine("Laundry", 2, new BigDecimal("20000"), new BigDecimal("40000"))
            );
        }
    }
}

// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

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
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Yashash va serviceItem qatorlaridan yakuniy hisobni yig'adi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class BillingService {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final StayDao stayDao;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private final ProvidedServiceDao providedServiceDao;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BillingService() {
        // Izoh: Amal bajariladi.
        this(new StayDao(), new ProvidedServiceDao());
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BillingService(StayDao stayDao, ProvidedServiceDao providedServiceDao) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.stayDao = stayDao;
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.providedServiceDao = providedServiceDao;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public BillingResult prepareBill(Stay stay) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<BillLine> lines = new ArrayList<>();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BillLine stayCharge = stayDao.stayBillLine(stay.getId());
        // Izoh: Amal bajariladi.
        stayCharge.setName(LanguageManager.text("bill.stay"));
        // Izoh: Amal bajariladi.
        lines.add(stayCharge);
        // Izoh: Amal bajariladi.
        lines.addAll(providedServiceDao.billLines(stay.getId()));
        // Izoh: Natija qaytariladi.
        return new BillingResult(lines, calculateTotal(lines));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static BigDecimal calculateTotal(List<BillLine> lines) {
        // Izoh: Natija qaytariladi.
        return lines.stream()
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .map(BillLine::getTotal)
                // Izoh: Amal bajariladi.
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}

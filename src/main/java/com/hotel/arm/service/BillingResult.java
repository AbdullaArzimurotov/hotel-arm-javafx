// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.service;

// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.BillLine;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Hisob ko'rinishini shakllantirish natijasi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public record BillingResult(List<BillLine> lines, BigDecimal total) {
}

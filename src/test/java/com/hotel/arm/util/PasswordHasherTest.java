// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import org.junit.jupiter.api.Test;

// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertFalse;
// Izoh: Kerakli kutubxona ulanadi.
import static org.junit.jupiter.api.Assertions.assertTrue;

// Izoh: Sinf yoki tuzilma e`lon qilinadi.
class PasswordHasherTest {
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void verifiesHashedPassword() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String hash = PasswordHasher.hash("newPassword123");

        // Izoh: Amal bajariladi.
        assertTrue(PasswordHasher.verify("newPassword123", hash));
        // Izoh: Amal bajariladi.
        assertFalse(PasswordHasher.verify("notogriParol", hash));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Test
    // Izoh: Ushbu qator kod oqimini belgilaydi.
    void verifiesLegacyPlainTextPassword() {
        // Izoh: Amal bajariladi.
        assertTrue(PasswordHasher.verify("hotel2026", "hotel2026"));
        // Izoh: Amal bajariladi.
        assertFalse(PasswordHasher.verify("boshqa", "hotel2026"));
    }
}

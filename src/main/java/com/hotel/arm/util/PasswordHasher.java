// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import javax.crypto.SecretKeyFactory;
// Izoh: Kerakli kutubxona ulanadi.
import javax.crypto.spec.PBEKeySpec;
// Izoh: Kerakli kutubxona ulanadi.
import java.security.GeneralSecurityException;
// Izoh: Kerakli kutubxona ulanadi.
import java.security.SecureRandom;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Base64;

/**
 * Admin parollarini PBKDF2 orqali hash qilish va tekshirish yordamchisi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class PasswordHasher {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final int ITERATIONS = 65_536;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final int SALT_BYTES = 16;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final int HASH_BITS = 256;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private PasswordHasher() {
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static String hash(String password) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        byte[] salt = new byte[SALT_BYTES];
        // Izoh: Amal bajariladi.
        new SecureRandom().nextBytes(salt);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        byte[] hash = pbkdf2(password.toCharArray(), salt, ITERATIONS);
        // Izoh: Natija qaytariladi.
        return ITERATIONS + ":"
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                + Base64.getEncoder().encodeToString(salt) + ":"
                // Izoh: Amal bajariladi.
                + Base64.getEncoder().encodeToString(hash);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static boolean verify(String password, String storedHash) {
        // Izoh: Shart tekshiriladi.
        if (password == null || storedHash == null || storedHash.isBlank()) {
            // Izoh: Natija qaytariladi.
            return false;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String[] parts = storedHash.split(":");
        // Izoh: Shart tekshiriladi.
        if (parts.length != 3) {
            // Izoh: Natija qaytariladi.
            return password.equals(storedHash);
        }
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            int iteration = Integer.parseInt(parts[0]);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            byte[] actual = pbkdf2(password.toCharArray(), salt, iteration);
            // Izoh: Natija qaytariladi.
            return constantTimeEquals(actual, expected);
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IllegalArgumentException error) {
            // Izoh: Natija qaytariladi.
            return false;
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static byte[] pbkdf2(char[] password, byte[] salt, int iteration) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            PBEKeySpec spec = new PBEKeySpec(password, salt, iteration, HASH_BITS);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            // Izoh: Natija qaytariladi.
            return factory.generateSecret(spec).getEncoded();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (GeneralSecurityException error) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IllegalStateException("Parolni hash qilishda error.", error);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static boolean constantTimeEquals(byte[] birinchi, byte[] ikkinchi) {
        // Izoh: Shart tekshiriladi.
        if (birinchi.length != ikkinchi.length) {
            // Izoh: Natija qaytariladi.
            return false;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        int farq = 0;
        // Izoh: Takrorlash jarayoni boshlanadi.
        for (int i = 0; i < birinchi.length; i++) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            farq |= birinchi[i] ^ ikkinchi[i];
        }
        // Izoh: Natija qaytariladi.
        return farq == 0;
    }
}

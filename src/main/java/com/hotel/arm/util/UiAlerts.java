// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.ButtonType;

// Izoh: Kerakli kutubxona ulanadi.
import java.util.Optional;

/**
 * Ilova bo'ylab message oynalarini bir xil usulda ko'rsatadi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class UiAlerts {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private UiAlerts() {
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void show(Alert.AlertType type, String text) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Alert alert = new Alert(type);
        // Izoh: Amal bajariladi.
        alert.setTitle(LanguageManager.text("app.title"));
        // Izoh: Amal bajariladi.
        alert.setHeaderText(null);
        // Izoh: Amal bajariladi.
        alert.setContentText(text);
        // Izoh: Amal bajariladi.
        alert.showAndWait();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static boolean confirm(String text) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.OK, ButtonType.CANCEL);
        // Izoh: Amal bajariladi.
        alert.setTitle(LanguageManager.text("app.title"));
        // Izoh: Amal bajariladi.
        alert.setHeaderText(null);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Optional<ButtonType> javob = alert.showAndWait();
        // Izoh: Natija qaytariladi.
        return javob.isPresent() && javob.get() == ButtonType.OK;
    }
}

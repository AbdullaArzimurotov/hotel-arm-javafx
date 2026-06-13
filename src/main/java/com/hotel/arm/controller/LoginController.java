// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.controller;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXML;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Label;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.PasswordField;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextField;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.HotelApp;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.DatabaseConnection;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.UiAlerts;

// Izoh: Kerakli kutubxona ulanadi.
import java.io.IOException;

/**
 * Tizimga checkInTimestamp oynasi kontrolleri.
 * Dastur ichki admin profili login va paroli orqali kirishni tekshiradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class LoginController {
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField usernameField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private PasswordField passwordField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label urlLabel;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        urlLabel.setText(DatabaseConnection.databaseUrl());
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void handleLogin() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String password = passwordField.getText() == null ? "" : passwordField.getText();
        // Izoh: Shart tekshiriladi.
        if (username.isBlank() || password.isBlank()) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.required"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Shart tekshiriladi.
            if (DatabaseConnection.verifyLogin(username, password)) {
                // Izoh: Amal bajariladi.
                MainController.resetNavigationState();
                // Izoh: Amal bajariladi.
                HotelApp.switchScene("/fxml/main.fxml", "app.title");
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            } else {
                // Izoh: Amal bajariladi.
                UiAlerts.show(Alert.AlertType.ERROR, LanguageManager.text("msg.error.login"));
            }
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IOException | RuntimeException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, error.getMessage());
        }
    }
}

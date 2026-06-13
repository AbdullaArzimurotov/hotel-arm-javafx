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
import javafx.scene.image.Image;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.image.ImageView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.stage.FileChooser;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.HotelApp;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.AdminProfile;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.AdminProfileService;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.DatabaseConnection;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.UiAlerts;

// Izoh: Kerakli kutubxona ulanadi.
import java.io.File;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.MissingResourceException;

/**
 * Admin profili sahifasi kontrolleri.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class ProfileController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final AdminProfileService adminProfileService = new AdminProfileService();
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Runnable profileUpdated;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField loginField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField nameField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField photoField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private PasswordField oldPasswordField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private PasswordField newPasswordField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private PasswordField repeatPasswordField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ImageView profileImage;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label photoInitialLabel;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        AdminProfile admin = adminProfileService.findProfile(DatabaseConnection.currentAdminId());
        // Izoh: Amal bajariladi.
        fillFields(admin);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void setProfileUpdated(Runnable profileUpdated) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        this.profileUpdated = profileUpdated;
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void choosePhoto() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FileChooser chooser = new FileChooser();
        // Izoh: Amal bajariladi.
        chooser.setTitle(LanguageManager.text("profile.choose_photo"));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        chooser.getExtensionFilters().addAll(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                new FileChooser.ExtensionFilter("All files", "*.*")
        );
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        File file = chooser.showOpenDialog(HotelApp.mainStage());
        // Izoh: Shart tekshiriladi.
        if (file != null) {
            // Izoh: Amal bajariladi.
            photoField.setText(file.getAbsolutePath());
            // Izoh: Amal bajariladi.
            updateImage(file.getAbsolutePath());
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void saveProfile() {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            AdminProfile admin = adminProfileService.updateProfile(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    DatabaseConnection.currentAdminId(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    loginField.getText(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    nameField.getText(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    photoField.getText()
            );
            // Izoh: Amal bajariladi.
            DatabaseConnection.setCurrentAdmin(admin);
            // Izoh: Amal bajariladi.
            fillFields(admin);
            // Izoh: Shart tekshiriladi.
            if (profileUpdated != null) {
                // Izoh: Amal bajariladi.
                profileUpdated.run();
            }
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.profile_saved"));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IllegalArgumentException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, message(error.getMessage()));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (RuntimeException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, error.getMessage());
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void updatePassword() {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            AdminProfile admin = adminProfileService.updatePasswordHash(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    DatabaseConnection.currentAdminId(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    oldPasswordField.getText(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    newPasswordField.getText(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    repeatPasswordField.getText()
            );
            // Izoh: Amal bajariladi.
            DatabaseConnection.setCurrentAdmin(admin);
            // Izoh: Amal bajariladi.
            oldPasswordField.clear();
            // Izoh: Amal bajariladi.
            newPasswordField.clear();
            // Izoh: Amal bajariladi.
            repeatPasswordField.clear();
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.password_changed"));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IllegalArgumentException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, message(error.getMessage()));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (RuntimeException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, error.getMessage());
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void fillFields(AdminProfile admin) {
        // Izoh: Amal bajariladi.
        loginField.setText(admin.getLogin());
        // Izoh: Amal bajariladi.
        nameField.setText(admin.getDisplayName());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        photoField.setText(admin.getPhotoPath() == null ? "" : admin.getPhotoPath());
        // Izoh: Amal bajariladi.
        updateImage(admin.getPhotoPath());
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void updateImage(String location) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        File file = location == null || location.isBlank() ? null : new File(location);
        // Izoh: Shart tekshiriladi.
        if (file != null && file.isFile()) {
            // Izoh: Amal bajariladi.
            profileImage.setImage(new Image(file.toURI().toString(), 144, 144, true, true, true));
            // Izoh: Amal bajariladi.
            photoInitialLabel.setText("");
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } else {
            // Izoh: Amal bajariladi.
            profileImage.setImage(null);
            // Izoh: Amal bajariladi.
            photoInitialLabel.setText(initialLetter());
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private String initialLetter() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String name = nameField.getText() == null || nameField.getText().isBlank()
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                ? loginField.getText()
                // Izoh: Amal bajariladi.
                : nameField.getText();
        // Izoh: Shart tekshiriladi.
        if (name == null || name.isBlank()) {
            // Izoh: Natija qaytariladi.
            return "A";
        }
        // Izoh: Natija qaytariladi.
        return name.trim().substring(0, 1).toUpperCase();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private String message(String key) {
        // Izoh: Shart tekshiriladi.
        if (key == null || key.isBlank()) {
            // Izoh: Natija qaytariladi.
            return "";
        }
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Natija qaytariladi.
            return key.startsWith("msg.") ? LanguageManager.text(key) : key;
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (MissingResourceException error) {
            // Izoh: Natija qaytariladi.
            return key;
        }
    }
}

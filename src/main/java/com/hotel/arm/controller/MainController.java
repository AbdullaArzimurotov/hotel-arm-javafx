// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.controller;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXML;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXMLLoader;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.Node;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Button;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.ComboBox;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Label;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.image.Image;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.image.ImageView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.StackPane;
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
// Izoh: Kerakli kutubxona ulanadi.
import java.io.File;
// Izoh: Kerakli kutubxona ulanadi.
import java.net.URL;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Asosiy boshqaruv oynasi kontrolleri.
 * Yon menyu, til almashtirish va markaziy sahifalarni yuklashni boshqaradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class MainController {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static AppSection lastSection = AppSection.ROOMS;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private StackPane contentBox;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label pageTitleLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label userLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ImageView sidebarProfileImage;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<String> languageSelector;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button roomsButton;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button guestsButton;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button bookingButton;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button checkInButton;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button servicesButton;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button billingButton;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Button profileButton;

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private AppSection currentSection = lastSection;

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void resetNavigationState() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        lastSection = AppSection.ROOMS;
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        refreshProfileData();
        // Izoh: Amal bajariladi.
        languageSelector.getItems().setAll("RU", "UZ");
        // Izoh: Amal bajariladi.
        languageSelector.setValue("uz".equals(LanguageManager.currentLanguageCode()) ? "UZ" : "RU");
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        languageSelector.valueProperty().addListener((observer, oldValue, newValue) -> {
            // Izoh: Shart tekshiriladi.
            if (newValue != null && !newValue.equals(oldValue)) {
                // Izoh: Amal bajariladi.
                LanguageManager.changeLanguage("UZ".equals(newValue) ? "uz" : "ru");
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                lastSection = currentSection == null ? lastSection : currentSection;
                // Izoh: Xavfli amal bajarishga tayyorlanadi.
                try {
                    // Izoh: Amal bajariladi.
                    HotelApp.switchScene("/fxml/main.fxml", "app.title");
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                } catch (IOException error) {
                    // Izoh: Amal bajariladi.
                    UiAlerts.show(Alert.AlertType.ERROR, error.getMessage());
                }
            }
        });
        // Izoh: Amal bajariladi.
        openSection(lastSection);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openRooms() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.ROOMS);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openGuests() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.GUESTS);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openBooking() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.BOOKING);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openCheckIn() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.CHECKIN);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openServices() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.SERVICES);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openBilling() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.CHECKOUT);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openProfile() {
        // Izoh: Amal bajariladi.
        openSection(AppSection.PROFILE);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void logout() {
        // Izoh: Amal bajariladi.
        DatabaseConnection.logout();
        // Izoh: Amal bajariladi.
        resetNavigationState();
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Amal bajariladi.
            HotelApp.switchScene("/fxml/login.fxml", "login.title");
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IOException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, error.getMessage());
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void openSection(AppSection section) {
        // Izoh: Shart tekshiriladi.
        if (loadCenter(section)) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            currentSection = section;
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            lastSection = section;
            // Izoh: Amal bajariladi.
            updateActiveButton(section);
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean loadCenter(AppSection section) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Sinf yoki tuzilma e`lon qilinadi.
            URL location = HotelApp.class.getResource(section.fxmlPath());
            // Izoh: Shart tekshiriladi.
            if (location == null) {
                // Izoh: Xato yuqoriga uzatiladi.
                throw new IOException("FXML topilmadi: " + section.fxmlPath());
            }
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            FXMLLoader loader = new FXMLLoader(location, LanguageManager.resources());
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            Node page = loader.load();
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            Object controller = loader.getController();
            // Izoh: Shart tekshiriladi.
            if (controller instanceof ProfileController profileController) {
                // Izoh: Amal bajariladi.
                profileController.setProfileUpdated(this::refreshProfileData);
            }
            // Izoh: Amal bajariladi.
            contentBox.getChildren().setAll(page);
            // Izoh: Amal bajariladi.
            pageTitleLabel.setText(LanguageManager.text(section.titleKey()));
            // Izoh: Natija qaytariladi.
            return true;
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IOException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, error.getMessage());
            // Izoh: Natija qaytariladi.
            return false;
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void updateActiveButton(AppSection section) {
        // Izoh: Takrorlash jarayoni boshlanadi.
        for (Button button : navigationButtons()) {
            // Izoh: Amal bajariladi.
            button.getStyleClass().remove("nav-button-active");
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Button activeButton = findButton(section);
        // Izoh: Shart tekshiriladi.
        if (activeButton != null && !activeButton.getStyleClass().contains("nav-button-active")) {
            // Izoh: Amal bajariladi.
            activeButton.getStyleClass().add("nav-button-active");
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private List<Button> navigationButtons() {
        // Izoh: Natija qaytariladi.
        return List.of(roomsButton, guestsButton, bookingButton, checkInButton,
                // Izoh: Amal bajariladi.
                servicesButton, billingButton, profileButton);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private Button findButton(AppSection section) {
        // Izoh: Natija qaytariladi.
        return switch (section) {
            // Izoh: Tanlov varianti bajariladi.
            case ROOMS -> roomsButton;
            // Izoh: Tanlov varianti bajariladi.
            case GUESTS -> guestsButton;
            // Izoh: Tanlov varianti bajariladi.
            case BOOKING -> bookingButton;
            // Izoh: Tanlov varianti bajariladi.
            case CHECKIN -> checkInButton;
            // Izoh: Tanlov varianti bajariladi.
            case SERVICES -> servicesButton;
            // Izoh: Tanlov varianti bajariladi.
            case CHECKOUT -> billingButton;
            // Izoh: Tanlov varianti bajariladi.
            case PROFILE -> profileButton;
        };
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void refreshProfileData() {
        // Izoh: Amal bajariladi.
        userLabel.setText(DatabaseConnection.currentAdminName());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String image = DatabaseConnection.currentProfilePhoto();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        File file = image == null || image.isBlank() ? null : new File(image);
        // Izoh: Shart tekshiriladi.
        if (file != null && file.isFile()) {
            // Izoh: Amal bajariladi.
            sidebarProfileImage.setImage(new Image(file.toURI().toString(), 54, 54, true, true, true));
            // Izoh: Amal bajariladi.
            sidebarProfileImage.setVisible(true);
            // Izoh: Amal bajariladi.
            sidebarProfileImage.setManaged(true);
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } else {
            // Izoh: Amal bajariladi.
            sidebarProfileImage.setImage(null);
            // Izoh: Amal bajariladi.
            sidebarProfileImage.setVisible(false);
            // Izoh: Amal bajariladi.
            sidebarProfileImage.setManaged(false);
        }
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private enum AppSection {
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        ROOMS("/fxml/rooms.fxml", "nav.rooms"),
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        GUESTS("/fxml/guests.fxml", "nav.guests"),
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        BOOKING("/fxml/booking.fxml", "nav.booking"),
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        CHECKIN("/fxml/checkin.fxml", "nav.checkin"),
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        SERVICES("/fxml/services.fxml", "nav.services"),
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        CHECKOUT("/fxml/billing.fxml", "nav.checkout"),
        // Izoh: Amal bajariladi.
        PROFILE("/fxml/profile.fxml", "nav.profile");

        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private final String fxmlPath;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private final String titleKey;

        // Izoh: Ushbu qator kod oqimini belgilaydi.
        AppSection(String fxmlPath, String titleKey) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.fxmlPath = fxmlPath;
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.titleKey = titleKey;
        }

        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public String fxmlPath() {
            // Izoh: Natija qaytariladi.
            return fxmlPath;
        }

        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public String titleKey() {
            // Izoh: Natija qaytariladi.
            return titleKey;
        }
    }
}

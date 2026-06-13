// Izoh: Paket nomi belgilanadi.
package com.hotel.arm;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.application.Application;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXMLLoader;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.geometry.Rectangle2D;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.Parent;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.Scene;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.stage.Screen;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.stage.Stage;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;

// Izoh: Kerakli kutubxona ulanadi.
import java.io.IOException;
// Izoh: Kerakli kutubxona ulanadi.
import java.net.URL;

/**
 * Ilovaning asosiy checkInTimestamp nuqtasi.
 * JavaFX oynalarini FXML va ResourceBundle yordamida yuklaydi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class HotelApp extends Application {
    /** Asosiy JavaFX sahnasi. */
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static Stage mainStage;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static WindowPreset currentPreset;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @Override
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public void start(Stage stage) throws IOException {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        mainStage = stage;
        // Izoh: Tanlov holati tekshiriladi.
        switchScene("/fxml/login.fxml", "login.title");
        // Izoh: Amal bajariladi.
        stage.show();
    }

    /**
     * Berilgan FXML faylini asosiy oynaga yuklaydi.
     *
     * @param fxmlPath FXML file manzili
     * @param titleKey window sarlavhasi kaliti
     * @throws IOException FXML yuklanmasa
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void switchScene(String fxmlPath, String titleKey) throws IOException {
        // Izoh: Sinf yoki tuzilma e`lon qilinadi.
        URL location = HotelApp.class.getResource(fxmlPath);
        // Izoh: Shart tekshiriladi.
        if (location == null) {
            // Izoh: Xato yuqoriga uzatiladi.
            throw new IOException("FXML topilmadi: " + fxmlPath);
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        FXMLLoader loader = new FXMLLoader(location, LanguageManager.resources());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Parent rootNode = loader.load();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Scene scene = new Scene(rootNode);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        WindowPreset nextPreset = WindowPreset.fromFxml(fxmlPath);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean presetChanged = nextPreset != currentPreset;
        // Izoh: Amal bajariladi.
        mainStage.setTitle(LanguageManager.text(titleKey));
        // Izoh: Amal bajariladi.
        mainStage.setScene(scene);
        // Izoh: Amal bajariladi.
        configureWindow(nextPreset, presetChanged);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentPreset = nextPreset;
    }

    /**
     * Asosiy sahnani qaytaradi.
     *
     * @return JavaFX Stage
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static Stage mainStage() {
        // Izoh: Natija qaytariladi.
        return mainStage;
    }

    /**
     * Ilovani ishga tushiradi.
     *
     * @param args buyruq qatori argumentlari
     */
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void main(String[] args) {
        // Izoh: Amal bajariladi.
        launch(args);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static void configureWindow(WindowPreset preset, boolean presetChanged) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double minWidth = Math.min(preset.minWidth, visualBounds.getWidth());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double minHeight = Math.min(preset.minHeight, visualBounds.getHeight());
        // Izoh: Amal bajariladi.
        mainStage.setMinWidth(minWidth);
        // Izoh: Amal bajariladi.
        mainStage.setMinHeight(minHeight);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double currentWidth = mainStage.getWidth();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double currentHeight = mainStage.getHeight();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean shouldResize = presetChanged
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                || currentWidth < minWidth
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                || currentHeight < minHeight
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                || currentWidth <= 1
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                || currentHeight <= 1;

        // Izoh: Shart tekshiriladi.
        if (shouldResize) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            double targetWidth = Math.min(Math.max(preset.prefWidth, minWidth), visualBounds.getWidth());
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            double targetHeight = Math.min(Math.max(preset.prefHeight, minHeight), visualBounds.getHeight());
            // Izoh: Amal bajariladi.
            mainStage.setWidth(targetWidth);
            // Izoh: Amal bajariladi.
            mainStage.setHeight(targetHeight);
            // Izoh: Amal bajariladi.
            mainStage.centerOnScreen();
        }
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private enum WindowPreset {
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        LOGIN(1240, 800, 1120, 740),
        // Izoh: Amal bajariladi.
        MAIN(1440, 900, 1280, 820);

        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private final double prefWidth;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private final double prefHeight;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private final double minWidth;
        // Izoh: Maydon yoki a`zo e`lon qilinadi.
        private final double minHeight;

        // Izoh: Ushbu qator kod oqimini belgilaydi.
        WindowPreset(double prefWidth, double prefHeight, double minWidth, double minHeight) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.prefWidth = prefWidth;
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.prefHeight = prefHeight;
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.minWidth = minWidth;
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            this.minHeight = minHeight;
        }

        // Izoh: Metod yoki konstruktor e`lon qilinadi.
        public static WindowPreset fromFxml(String fxmlPath) {
            // Izoh: Natija qaytariladi.
            return fxmlPath.contains("checkInTimestamp") ? LOGIN : MAIN;
        }
    }
}

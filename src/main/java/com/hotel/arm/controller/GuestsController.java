// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.controller;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.collections.FXCollections;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXML;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Label;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableColumn;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextField;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextInputControl;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.GuestDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.TableCells;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.UiAlerts;

/**
 * Mehmonlarni ro'yxatga olish va boshqarish oynasi kontrolleri.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class GuestsController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final GuestDao guestDao = new GuestDao();

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<Guest> guestsTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Guest, String> fullNameColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Guest, String> roomColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Guest, String> statusColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField fullNameField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField passportField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField phoneField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField searchField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailFullNameLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailPassportLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailPhoneLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailRoomLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailRoomTypeLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailStatusLabel;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        TableCells.textColumn(fullNameColumn, guest -> LookupValues.cleanValue(guest.getFullName()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(roomColumn, guest -> LookupValues.cleanValue(guest.getRoomNumber()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(statusColumn, guest -> LookupValues.localizeRoomStatus(guest.getRoomStatus()));
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(fullNameColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(roomColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(statusColumn);
        // Izoh: Amal bajariladi.
        guestsTable.setPlaceholder(TableCells.placeholder("guest.empty"));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        guestsTable.getSelectionModel().selectedItemProperty().addListener(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                (observer, oldValue, newValue) -> guestSelected(newValue)
        );
        // Izoh: Amal bajariladi.
        refreshGuestDetails(null);
        // Izoh: Amal bajariladi.
        loadGuests();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadGuests() {
        // Izoh: Amal bajariladi.
        guestsTable.setItems(FXCollections.observableArrayList(guestDao.findAll()));
        // Izoh: Amal bajariladi.
        guestsTable.getSelectionModel().clearSelection();
        // Izoh: Amal bajariladi.
        refreshGuestDetails(null);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void add() {
        // Izoh: Shart tekshiriladi.
        if (!isFormValid()) {
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest guest = new Guest(0, fullNameField.getText().trim(), passportField.getText().trim(),
                // Izoh: Amal bajariladi.
                phoneField.getText().trim());
        // Izoh: Amal bajariladi.
        guestDao.save(guest);
        // Izoh: Amal bajariladi.
        clear();
        // Izoh: Amal bajariladi.
        loadGuests();
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.saved"));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void edit() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest selected = guestsTable.getSelectionModel().getSelectedItem();
        // Izoh: Shart tekshiriladi.
        if (selected == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Shart tekshiriladi.
        if (!isFormValid()) {
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        selected.setFullName(fullNameField.getText().trim());
        // Izoh: Amal bajariladi.
        selected.setPassportData(passportField.getText().trim());
        // Izoh: Amal bajariladi.
        selected.setPhoneNumber(phoneField.getText().trim());
        // Izoh: Amal bajariladi.
        guestDao.update(selected);
        // Izoh: Amal bajariladi.
        loadGuests();
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.saved"));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void delete() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Guest selected = guestsTable.getSelectionModel().getSelectedItem();
        // Izoh: Shart tekshiriladi.
        if (selected == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Shart tekshiriladi.
        if (UiAlerts.confirm(LanguageManager.text("msg.confirm.delete"))) {
            // Izoh: Amal bajariladi.
            guestDao.delete(selected.getId());
            // Izoh: Amal bajariladi.
            clear();
            // Izoh: Amal bajariladi.
            loadGuests();
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void search() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String text = searchField.getText() == null ? "" : searchField.getText().trim();
        // Izoh: Shart tekshiriladi.
        if (text.isBlank()) {
            // Izoh: Amal bajariladi.
            loadGuests();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } else {
            // Izoh: Amal bajariladi.
            guestsTable.setItems(FXCollections.observableArrayList(guestDao.search(text)));
            // Izoh: Amal bajariladi.
            guestsTable.getSelectionModel().clearSelection();
            // Izoh: Amal bajariladi.
            refreshGuestDetails(null);
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void clear() {
        // Izoh: Amal bajariladi.
        fullNameField.clear();
        // Izoh: Amal bajariladi.
        passportField.clear();
        // Izoh: Amal bajariladi.
        phoneField.clear();
        // Izoh: Amal bajariladi.
        guestsTable.getSelectionModel().clearSelection();
        // Izoh: Amal bajariladi.
        markFieldError(fullNameField, false);
        // Izoh: Amal bajariladi.
        markFieldError(passportField, false);
        // Izoh: Amal bajariladi.
        refreshGuestDetails(null);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void guestSelected(Guest guest) {
        // Izoh: Shart tekshiriladi.
        if (guest != null) {
            // Izoh: Amal bajariladi.
            fullNameField.setText(guest.getFullName());
            // Izoh: Amal bajariladi.
            passportField.setText(guest.getPassportData());
            // Izoh: Amal bajariladi.
            phoneField.setText(guest.getPhoneNumber());
        }
        // Izoh: Amal bajariladi.
        refreshGuestDetails(guest);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean isFormValid() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean fullNameError = fullNameField.getText() == null || fullNameField.getText().trim().isBlank();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean passportError = passportField.getText() == null || passportField.getText().trim().isBlank();
        // Izoh: Amal bajariladi.
        markFieldError(fullNameField, fullNameError);
        // Izoh: Amal bajariladi.
        markFieldError(passportField, passportError);
        // Izoh: Shart tekshiriladi.
        if (fullNameError || passportError) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.required"));
            // Izoh: Natija qaytariladi.
            return false;
        }
        // Izoh: Natija qaytariladi.
        return true;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void markFieldError(TextInputControl field, boolean hasError) {
        // Izoh: Amal bajariladi.
        field.getStyleClass().remove("error");
        // Izoh: Shart tekshiriladi.
        if (hasError) {
            // Izoh: Amal bajariladi.
            field.getStyleClass().add("error");
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void refreshGuestDetails(Guest guest) {
        // Izoh: Shart tekshiriladi.
        if (guest == null) {
            // Izoh: Amal bajariladi.
            detailFullNameLabel.setText(LanguageManager.text("details.no_guest_selected"));
            // Izoh: Amal bajariladi.
            detailPassportLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailPhoneLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailRoomLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailRoomTypeLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailStatusLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        detailFullNameLabel.setText(LookupValues.cleanValue(guest.getFullName()));
        // Izoh: Amal bajariladi.
        detailPassportLabel.setText(LookupValues.cleanValue(guest.getPassportData()));
        // Izoh: Amal bajariladi.
        detailPhoneLabel.setText(LookupValues.cleanValue(guest.getPhoneNumber()));
        // Izoh: Amal bajariladi.
        detailRoomLabel.setText(LookupValues.cleanValue(guest.getRoomNumber()));
        // Izoh: Amal bajariladi.
        detailRoomTypeLabel.setText(LookupValues.localizeRoomType(guest.getRoomType()));
        // Izoh: Amal bajariladi.
        detailStatusLabel.setText(LookupValues.localizeRoomStatus(guest.getRoomStatus()));
    }
}

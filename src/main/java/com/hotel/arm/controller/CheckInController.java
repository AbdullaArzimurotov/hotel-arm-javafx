// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.controller;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.collections.FXCollections;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXML;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableColumn;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextField;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.BillLine;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Guest;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.PrintService;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.TableCells;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.UiAlerts;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.CheckInResult;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.StayService;

// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Mehmonni checkIn oynasi kontrolleri.
 * Faol bronni topadi, hujjat ma'lumotlarini tekshiradi va stayCharge yozuvini yaratadi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class CheckInController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final StayService stayService = new StayService();
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Stay lastStay;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Guest lastGuest;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Room lastRoom;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Booking lastBooking;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField passportSearchField;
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
    private TableView<Booking> bookingsTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> guestColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> passportColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, Integer> roomColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> roomTypeColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, LocalDate> startColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, LocalDate> endColumn;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        TableCells.textColumn(guestColumn, booking -> LookupValues.cleanValue(booking.getGuestFullName()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(passportColumn, booking -> LookupValues.cleanValue(booking.getPassportData()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(roomColumn, Booking::getRoomNumber);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(roomTypeColumn, booking -> LookupValues.localizeRoomType(booking.getRoomType()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(startColumn, Booking::getStartDate);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(endColumn, Booking::getEndDate);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(guestColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(passportColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(roomTypeColumn);
        // Izoh: Amal bajariladi.
        bookingsTable.setPlaceholder(TableCells.placeholder("booking.active.empty"));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        bookingsTable.getSelectionModel().selectedItemProperty().addListener(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                (observer, oldValue, newValue) -> bookingSelected(newValue)
        );
        // Izoh: Amal bajariladi.
        loadBookings();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadBookings() {
        // Izoh: Amal bajariladi.
        bookingsTable.setItems(FXCollections.observableArrayList(stayService.findActiveBookings()));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void search() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String passport = passportSearchField.getText() == null ? "" : passportSearchField.getText().trim();
        // Izoh: Shart tekshiriladi.
        if (passport.isBlank()) {
            // Izoh: Amal bajariladi.
            loadBookings();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } else {
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            bookingsTable.setItems(FXCollections.observableArrayList(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    stayService.findActiveBookingsByPassport(passport)
            ));
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void checkIn() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Booking booking = bookingsTable.getSelectionModel().getSelectedItem();
        // Izoh: Shart tekshiriladi.
        if (booking == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select_booking"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Shart tekshiriladi.
        if (fullNameField.getText() == null || fullNameField.getText().trim().isBlank()
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                || passportField.getText() == null || passportField.getText().trim().isBlank()) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.required"));
            // Izoh: Amal bajariladi.
            return;
        }

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        CheckInResult result = stayService.checkIn(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                booking,
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                fullNameField.getText().trim(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                passportField.getText().trim(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                phoneField.getText().trim()
        );
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        lastStay = result.stay();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        lastGuest = result.guest();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        lastRoom = result.room();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        lastBooking = result.booking();
        // Izoh: Amal bajariladi.
        loadBookings();
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.checkin"));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void printCard() {
        // Izoh: Shart tekshiriladi.
        if (lastStay == null || lastGuest == null || lastRoom == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.print_card"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<BillLine> services = stayService.billLines(lastStay.getId());
        // Izoh: Amal bajariladi.
        PrintService.printGuestCard(lastGuest, lastRoom, lastStay, lastBooking, services);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void bookingSelected(Booking booking) {
        // Izoh: Shart tekshiriladi.
        if (booking != null) {
            // Izoh: Amal bajariladi.
            fullNameField.setText(booking.getGuestFullName());
            // Izoh: Amal bajariladi.
            passportField.setText(booking.getPassportData());
            // Izoh: Amal bajariladi.
            phoneField.setText(booking.getPhoneNumber());
        }
    }
}

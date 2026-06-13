// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.controller;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.collections.FXCollections;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.fxml.FXML;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.ComboBox;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.DatePicker;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableColumn;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextField;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Booking;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.BookingService;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LookupValues;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.TableCells;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.UiAlerts;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.LinkedHashMap;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.Map;

/**
 * Xonani band qilish oynasi kontrolleri.
 * Guest mavjudligini tekshiradi, kerak bo'lsa yaratadi va booking yozuvini saqlaydi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class BookingController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final BookingService bookingService = new BookingService();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final Map<String, String> roomTypeMap = new LinkedHashMap<>();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final Map<String, String> historyStatusMap = new LinkedHashMap<>();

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
    private DatePicker startPicker;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private DatePicker endPicker;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<String> roomTypeSelector;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<Room> roomsTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Room, Integer> numberColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Room, String> typeColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Room, BigDecimal> priceColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<Booking> bookingsTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> bookingGuestColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> bookingPassportColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, Integer> bookingRoomColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> bookingTypeColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, LocalDate> bookingStartColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, LocalDate> bookingEndColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField historySearchField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<String> historyStatusSelector;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<Booking> bookingHistoryTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> historyGuestColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> historyPassportColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, Integer> historyRoomColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> historyTypeColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, String> historyStatusColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, LocalDate> historyStartColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Booking, LocalDate> historyEndColumn;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(numberColumn, Room::getRoomNumber);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(typeColumn, room -> LookupValues.localizeRoomType(room.getType()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(priceColumn, Room::getDailyPrice);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(bookingGuestColumn, booking -> LookupValues.cleanValue(booking.getGuestFullName()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(bookingPassportColumn, booking -> LookupValues.cleanValue(booking.getPassportData()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(bookingRoomColumn, Booking::getRoomNumber);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(bookingTypeColumn, booking -> LookupValues.localizeRoomType(booking.getRoomType()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(bookingStartColumn, Booking::getStartDate);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(bookingEndColumn, Booking::getEndDate);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyGuestColumn, booking -> LookupValues.cleanValue(booking.getGuestFullName()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyPassportColumn, booking -> LookupValues.cleanValue(booking.getPassportData()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(historyRoomColumn, Booking::getRoomNumber);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyTypeColumn, booking -> LookupValues.localizeRoomType(booking.getRoomType()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyStatusColumn, booking -> LookupValues.localizeBookingStatus(booking.getStatus()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(historyStartColumn, Booking::getStartDate);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(historyEndColumn, Booking::getEndDate);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(typeColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(bookingGuestColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(bookingPassportColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(bookingTypeColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyGuestColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyPassportColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyTypeColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyStatusColumn);
        // Izoh: Amal bajariladi.
        roomTypeMap.putAll(LookupValues.roomTypeOptions());
        // Izoh: Amal bajariladi.
        historyStatusMap.putAll(LookupValues.bookingStatusOptions(true));
        // Izoh: Amal bajariladi.
        roomTypeSelector.getItems().setAll(roomTypeMap.keySet());
        // Izoh: Amal bajariladi.
        roomTypeSelector.getSelectionModel().selectFirst();
        // Izoh: Amal bajariladi.
        historyStatusSelector.getItems().setAll(historyStatusMap.keySet());
        // Izoh: Amal bajariladi.
        historyStatusSelector.getSelectionModel().selectFirst();
        // Izoh: Amal bajariladi.
        roomsTable.setPlaceholder(TableCells.placeholder("booking.search.empty"));
        // Izoh: Amal bajariladi.
        bookingsTable.setPlaceholder(TableCells.placeholder("booking.active.empty"));
        // Izoh: Amal bajariladi.
        bookingHistoryTable.setPlaceholder(TableCells.placeholder("booking.history.empty"));
        // Izoh: Amal bajariladi.
        loadBookings();
        // Izoh: Amal bajariladi.
        loadBookingHistory();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void search() {
        // Izoh: Shart tekshiriladi.
        if (!isDateRangeValid()) {
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String roomType = roomTypeMap.get(roomTypeSelector.getValue());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<Room> rooms = bookingService.findAvailableRooms(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                startPicker.getValue(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                endPicker.getValue(),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                roomType
        );
        // Izoh: Amal bajariladi.
        roomsTable.setItems(FXCollections.observableArrayList(rooms));
        // Izoh: Amal bajariladi.
        roomsTable.getSelectionModel().clearSelection();
        // Izoh: Shart tekshiriladi.
        if (rooms.isEmpty()) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.info.no_rooms"));
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void book() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Room room = roomsTable.getSelectionModel().getSelectedItem();
        // Izoh: Shart tekshiriladi.
        if (room == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select_room"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Shart tekshiriladi.
        if (!isDateRangeValid() || !isGuestFormValid()) {
            // Izoh: Amal bajariladi.
            return;
        }

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate start = startPicker.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate end = endPicker.getValue();
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            bookingService.book(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    room,
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    fullNameField.getText().trim(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    passportField.getText().trim(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    phoneField.getText().trim(),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    start,
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    end
            );
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.booking"));
            // Izoh: Amal bajariladi.
            search();
            // Izoh: Amal bajariladi.
            loadBookings();
            // Izoh: Amal bajariladi.
            loadBookingHistory();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IllegalStateException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, LanguageManager.text("msg.error.room_taken"));
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadBookings() {
        // Izoh: Amal bajariladi.
        bookingsTable.setItems(FXCollections.observableArrayList(bookingService.findActiveBookings()));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadBookingHistory() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String searchText = historySearchField == null ? "" : historySearchField.getText().trim();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String status = historyStatusMap.getOrDefault(historyStatusSelector.getValue(), "");
        // Izoh: Amal bajariladi.
        bookingHistoryTable.setItems(FXCollections.observableArrayList(bookingService.bookingHistory(searchText, status)));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean isDateRangeValid() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate start = startPicker.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate end = endPicker.getValue();
        // Izoh: Shart tekshiriladi.
        if (!BookingService.isDateRangeValid(start, end)) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.date"));
            // Izoh: Natija qaytariladi.
            return false;
        }
        // Izoh: Natija qaytariladi.
        return true;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private boolean isGuestFormValid() {
        // Izoh: Shart tekshiriladi.
        if (fullNameField.getText() == null || fullNameField.getText().trim().isBlank()
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                || passportField.getText() == null || passportField.getText().trim().isBlank()) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.required"));
            // Izoh: Natija qaytariladi.
            return false;
        }
        // Izoh: Natija qaytariladi.
        return true;
    }
}

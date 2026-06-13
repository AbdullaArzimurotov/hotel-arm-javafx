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
import javafx.scene.control.Label;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableColumn;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableRow;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableView;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.RoomDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Room;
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
 * Xonalar oynasi kontrolleri.
 * Room holatini ko'rish, filtr qilish va bo'sh room search vazifalarini bajaradi.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class RoomsController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final RoomDao roomDao = new RoomDao();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final Map<String, String> statusMap = new LinkedHashMap<>();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final Map<String, String> roomTypeMap = new LinkedHashMap<>();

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
    private TableColumn<Room, String> statusColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Room, String> guestColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<String> statusSelector;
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
    private Label detailNumberLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailTypeLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailStatusLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailGuestLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label detailPeriodLabel;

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
        TableCells.textColumn(statusColumn, room -> LookupValues.localizeRoomStatus(room.getStatus()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(guestColumn, room -> LookupValues.cleanValue(room.getLinkedGuest()));
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(typeColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(statusColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(guestColumn);

        // Izoh: Amal bajariladi.
        statusMap.putAll(LookupValues.roomStatusOptions(true));
        // Izoh: Amal bajariladi.
        roomTypeMap.putAll(LookupValues.roomTypeOptions());

        // Izoh: Amal bajariladi.
        statusSelector.getItems().setAll(statusMap.keySet());
        // Izoh: Amal bajariladi.
        statusSelector.setValue(LanguageManager.text("filter.all"));
        // Izoh: Amal bajariladi.
        roomTypeSelector.getItems().setAll(roomTypeMap.keySet());
        // Izoh: Amal bajariladi.
        roomTypeSelector.getSelectionModel().selectFirst();
        // Izoh: Amal bajariladi.
        roomsTable.setPlaceholder(TableCells.placeholder("room.empty"));

        // Izoh: Ushbu qator kod oqimini belgilaydi.
        roomsTable.setRowFactory(table -> new TableRow<>() {
            // Izoh: Annotatsiya bog`lanishni belgilaydi.
            @Override
            // Izoh: Metod yoki konstruktor e`lon qilinadi.
            protected void updateItem(Room room, boolean header) {
                // Izoh: Amal bajariladi.
                super.updateItem(room, header);
                // Izoh: Amal bajariladi.
                getStyleClass().removeAll("status-free", "status-occupied", "status-booked");
                // Izoh: Shart tekshiriladi.
                if (!header && room != null) {
                    // Izoh: Shart tekshiriladi.
                    if (LookupValues.ROOM_STATUS_FREE.equalsIgnoreCase(room.getStatus())) {
                        // Izoh: Amal bajariladi.
                        getStyleClass().add("status-free");
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    } else if (LookupValues.ROOM_STATUS_OCCUPIED.equalsIgnoreCase(room.getStatus())) {
                        // Izoh: Amal bajariladi.
                        getStyleClass().add("status-occupied");
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    } else if (LookupValues.ROOM_STATUS_BOOKED.equalsIgnoreCase(room.getStatus())) {
                        // Izoh: Amal bajariladi.
                        getStyleClass().add("status-booked");
                    }
                }
            }
        });
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        roomsTable.getSelectionModel().selectedItemProperty().addListener(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                (observer, oldValue, newValue) -> refreshRoomDetails(newValue)
        );

        // Izoh: Amal bajariladi.
        refreshRoomDetails(null);
        // Izoh: Amal bajariladi.
        loadRooms();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadRooms() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String selected = statusSelector.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String status = statusMap.getOrDefault(selected, "");
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<Room> rooms = status.isBlank() ? roomDao.findAll() : roomDao.findByStatus(status);
        // Izoh: Amal bajariladi.
        roomsTable.setItems(FXCollections.observableArrayList(rooms));
        // Izoh: Amal bajariladi.
        roomsTable.getSelectionModel().clearSelection();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void searchAvailableRoom() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate start = startPicker.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate end = endPicker.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String tur = roomTypeMap.get(roomTypeSelector.getValue());
        // Izoh: Shart tekshiriladi.
        if (start == null || end == null || tur == null || !end.isAfter(start)) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.date"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<Room> rooms = roomDao.findAvailableRooms(start, end, tur);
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

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void refreshRoomDetails(Room room) {
        // Izoh: Shart tekshiriladi.
        if (room == null) {
            // Izoh: Amal bajariladi.
            detailNumberLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailTypeLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailStatusLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            detailGuestLabel.setText(LanguageManager.text("details.no_room_selected"));
            // Izoh: Amal bajariladi.
            detailPeriodLabel.setText(LanguageManager.text("details.none"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        detailNumberLabel.setText(String.valueOf(room.getRoomNumber()));
        // Izoh: Amal bajariladi.
        detailTypeLabel.setText(LookupValues.localizeRoomType(room.getType()));
        // Izoh: Amal bajariladi.
        detailStatusLabel.setText(LookupValues.localizeRoomStatus(room.getStatus()));
        // Izoh: Amal bajariladi.
        detailGuestLabel.setText(LookupValues.cleanValue(room.getLinkedGuest()));
        // Izoh: Amal bajariladi.
        detailPeriodLabel.setText(LookupValues.cleanValue(room.getLinkedPeriod()));
    }
}

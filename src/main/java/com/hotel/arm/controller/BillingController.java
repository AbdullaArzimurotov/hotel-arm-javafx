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
import javafx.scene.control.TableView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextField;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.BillLine;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.BillingResult;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.BillingService;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.service.StayService;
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
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDateTime;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.format.DateTimeFormatter;

/**
 * Hisob shakllantirish va chiqishni rasmiylashtirish oynasi kontrolleri.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class BillingController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final StayService stayService = new StayService();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final BillingService billingService = new BillingService();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private List<BillLine> currentLines = new ArrayList<>();
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private BigDecimal currentTotal = BigDecimal.ZERO;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<Stay> staySelector;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<BillLine> billingTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<BillLine, String> nameColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<BillLine, Integer> quantityColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<BillLine, BigDecimal> priceColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<BillLine, BigDecimal> totalColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Label totalLabel;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField historySearchField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private DatePicker historyStartPicker;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private DatePicker historyEndPicker;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<Stay> historyTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, String> historyGuestColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, String> historyPassportColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, Integer> historyRoomColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, String> historyTypeColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, String> historyCheckInColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, String> historyCheckOutColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<Stay, BigDecimal> historyTotalColumn;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        TableCells.textColumn(nameColumn, BillLine::getName);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(quantityColumn, BillLine::getQuantity);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(priceColumn, BillLine::getPrice);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(totalColumn, BillLine::getTotal);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(nameColumn);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyGuestColumn, stay -> LookupValues.cleanValue(stay.getGuestFullName()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyPassportColumn, stay -> LookupValues.cleanValue(stay.getPassportData()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(historyRoomColumn, Stay::getRoomNumber);
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyTypeColumn, stay -> LookupValues.localizeRoomType(stay.getRoomType()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyCheckInColumn, stay -> formatDateTime(stay.getCheckInTime()));
        // Izoh: Amal bajariladi.
        TableCells.textColumn(historyCheckOutColumn, stay -> formatDateTime(stay.getCheckOutTime()));
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(historyTotalColumn, Stay::getTotalCost);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyGuestColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyPassportColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyTypeColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyCheckInColumn);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(historyCheckOutColumn);
        // Izoh: Amal bajariladi.
        billingTable.setPlaceholder(TableCells.placeholder("bill.empty"));
        // Izoh: Amal bajariladi.
        historyTable.setPlaceholder(TableCells.placeholder("stay.history.empty"));
        // Izoh: Amal bajariladi.
        staySelector.valueProperty().addListener((observer, oldValue, newValue) -> refreshBill());
        // Izoh: Amal bajariladi.
        loadStays();
        // Izoh: Amal bajariladi.
        loadCheckoutHistory();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadStays() {
        // Izoh: Amal bajariladi.
        staySelector.setItems(FXCollections.observableArrayList(stayService.findActiveStays()));
        // Izoh: Shart tekshiriladi.
        if (!staySelector.getItems().isEmpty()) {
            // Izoh: Amal bajariladi.
            staySelector.getSelectionModel().selectFirst();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } else {
            // Izoh: Amal bajariladi.
            billingTable.getItems().clear();
            // Izoh: Amal bajariladi.
            totalLabel.setText(LanguageManager.text("bill.total") + ": 0");
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void refreshBill() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = staySelector.getValue();
        // Izoh: Shart tekshiriladi.
        if (stay == null) {
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BillingResult result = billingService.prepareBill(stay);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentLines = new ArrayList<>(result.lines());
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentTotal = result.total();
        // Izoh: Amal bajariladi.
        billingTable.setItems(FXCollections.observableArrayList(currentLines));
        // Izoh: Amal bajariladi.
        totalLabel.setText(LanguageManager.text("bill.total") + ": " + currentTotal);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void processCheckout() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = staySelector.getValue();
        // Izoh: Shart tekshiriladi.
        if (stay == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        currentTotal = stayService.processCheckout(stay.getId());
        // Izoh: Amal bajariladi.
        totalLabel.setText(LanguageManager.text("bill.total") + ": " + currentTotal);
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.checkout") + " " + currentTotal);
        // Izoh: Amal bajariladi.
        loadStays();
        // Izoh: Amal bajariladi.
        loadCheckoutHistory();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void printBill() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = staySelector.getValue();
        // Izoh: Shart tekshiriladi.
        if (stay == null || currentLines.isEmpty()) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        PrintService.printBillDocument(stay, currentLines, currentTotal);
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadCheckoutHistory() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        String searchText = historySearchField == null ? "" : historySearchField.getText().trim();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate start = historyStartPicker == null ? null : historyStartPicker.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate end = historyEndPicker == null ? null : historyEndPicker.getValue();
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        historyTable.setItems(FXCollections.observableArrayList(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                stayService.checkoutHistory(searchText, start, end)
        ));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private String formatDateTime(LocalDateTime time) {
        // Izoh: Natija qaytariladi.
        return time == null ? LanguageManager.text("details.none") : DATE_TIME_FORMATTER.format(time);
    }
}

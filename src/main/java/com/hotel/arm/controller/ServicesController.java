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
import javafx.scene.control.Spinner;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.SpinnerValueFactory;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableColumn;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableView;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TextField;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.ProvidedServiceDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.StayDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.dao.ServiceItemDao;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.Stay;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.model.ServiceItem;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.TableCells;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.LanguageManager;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.util.UiAlerts;

// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;

/**
 * Xizmatlarni boshqarish va guest hisobiga serviceItem qo'shish oynasi kontrolleri.
 *
 * @author Arzimurotov A.M.
 * @version 1.0
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public class ServicesController {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final ServiceItemDao serviceItemDao = new ServiceItemDao();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final StayDao stayDao = new StayDao();
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private final ProvidedServiceDao providedServiceDao = new ProvidedServiceDao();

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableView<ServiceItem> servicesTable;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<ServiceItem, String> nameColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TableColumn<ServiceItem, BigDecimal> priceColumn;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField nameField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private TextField priceField;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<Stay> staySelector;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private ComboBox<ServiceItem> serviceSelector;
    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private Spinner<Integer> quantitySpinner;

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void initialize() {
        // Izoh: Amal bajariladi.
        TableCells.textColumn(nameColumn, ServiceItem::getServiceName);
        // Izoh: Amal bajariladi.
        TableCells.objectColumn(priceColumn, ServiceItem::getPrice);
        // Izoh: Amal bajariladi.
        TableCells.installTooltipCell(nameColumn);
        // Izoh: Amal bajariladi.
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        servicesTable.getSelectionModel().selectedItemProperty().addListener(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                (observer, oldValue, newValue) -> serviceSelected(newValue)
        );
        // Izoh: Amal bajariladi.
        loadData();
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void loadData() {
        // Izoh: Amal bajariladi.
        servicesTable.setItems(FXCollections.observableArrayList(serviceItemDao.findAll()));
        // Izoh: Amal bajariladi.
        serviceSelector.setItems(FXCollections.observableArrayList(serviceItemDao.findAll()));
        // Izoh: Amal bajariladi.
        staySelector.setItems(FXCollections.observableArrayList(stayDao.findActiveStays()));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void add() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        ServiceItem serviceItem = readForm();
        // Izoh: Shart tekshiriladi.
        if (serviceItem == null) {
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        serviceItemDao.save(serviceItem);
        // Izoh: Amal bajariladi.
        clear();
        // Izoh: Amal bajariladi.
        loadData();
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.saved"));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void edit() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        ServiceItem selected = servicesTable.getSelectionModel().getSelectedItem();
        // Izoh: Shart tekshiriladi.
        if (selected == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        ServiceItem serviceItem = readForm();
        // Izoh: Shart tekshiriladi.
        if (serviceItem == null) {
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        serviceItem.setId(selected.getId());
        // Izoh: Amal bajariladi.
        serviceItemDao.update(serviceItem);
        // Izoh: Amal bajariladi.
        clear();
        // Izoh: Amal bajariladi.
        loadData();
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.saved"));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void delete() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        ServiceItem selected = servicesTable.getSelectionModel().getSelectedItem();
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
            serviceItemDao.delete(selected.getId());
            // Izoh: Amal bajariladi.
            clear();
            // Izoh: Amal bajariladi.
            loadData();
        }
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void addToBill() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stay stay = staySelector.getValue();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        ServiceItem serviceItem = serviceSelector.getValue();
        // Izoh: Shart tekshiriladi.
        if (stay == null || serviceItem == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.select"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Amal bajariladi.
        providedServiceDao.save(stay.getId(), serviceItem.getId(), quantitySpinner.getValue());
        // Izoh: Amal bajariladi.
        UiAlerts.show(Alert.AlertType.INFORMATION, LanguageManager.text("msg.success.service_added"));
    }

    // Izoh: Annotatsiya bog`lanishni belgilaydi.
    @FXML
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void clear() {
        // Izoh: Amal bajariladi.
        nameField.clear();
        // Izoh: Amal bajariladi.
        priceField.clear();
        // Izoh: Amal bajariladi.
        servicesTable.getSelectionModel().clearSelection();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private ServiceItem readForm() {
        // Izoh: Shart tekshiriladi.
        if (nameField.getText() == null || nameField.getText().trim().isBlank()
                // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                || priceField.getText() == null || priceField.getText().trim().isBlank()) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.required"));
            // Izoh: Natija qaytariladi.
            return null;
        }
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Natija qaytariladi.
            return new ServiceItem(0, nameField.getText().trim(), new BigDecimal(priceField.getText().trim()));
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (NumberFormatException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.WARNING, LanguageManager.text("msg.error.number"));
            // Izoh: Natija qaytariladi.
            return null;
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private void serviceSelected(ServiceItem serviceItem) {
        // Izoh: Shart tekshiriladi.
        if (serviceItem != null) {
            // Izoh: Amal bajariladi.
            nameField.setText(serviceItem.getServiceName());
            // Izoh: Amal bajariladi.
            priceField.setText(String.valueOf(serviceItem.getPrice()));
        }
    }
}

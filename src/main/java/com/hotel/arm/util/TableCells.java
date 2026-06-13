// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.beans.property.ReadOnlyObjectWrapper;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.beans.property.ReadOnlyStringWrapper;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Label;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableCell;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.TableColumn;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Tooltip;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.OverrunStyle;

// Izoh: Kerakli kutubxona ulanadi.
import java.util.function.Function;

/**
 * TableView ustunlarini ixcham va bir xil ko'rinishda sozlash yordamchilari.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class TableCells {
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private TableCells() {
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static <S> void textColumn(TableColumn<S, String> column, Function<S, String> getter) {
        // Izoh: Amal bajariladi.
        column.setCellValueFactory(row -> new ReadOnlyStringWrapper(getter.apply(row.getValue())));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static <S, T> void objectColumn(TableColumn<S, T> column, Function<S, T> getter) {
        // Izoh: Amal bajariladi.
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(getter.apply(row.getValue())));
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static <S> void installTooltipCell(TableColumn<S, String> column) {
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        column.setCellFactory(tableColumn -> new TableCell<>() {
            // Izoh: Metod yoki konstruktor e`lon qilinadi.
            private final Tooltip tooltip = new Tooltip();

            {
                // Izoh: Amal bajariladi.
                tooltip.setWrapText(true);
                // Izoh: Amal bajariladi.
                tooltip.setMaxWidth(420);
            }

            // Izoh: Annotatsiya bog`lanishni belgilaydi.
            @Override
            // Izoh: Metod yoki konstruktor e`lon qilinadi.
            protected void updateItem(String item, boolean empty) {
                // Izoh: Amal bajariladi.
                super.updateItem(item, empty);
                // Izoh: Shart tekshiriladi.
                if (empty || item == null || item.isBlank()) {
                    // Izoh: Amal bajariladi.
                    setText(null);
                    // Izoh: Amal bajariladi.
                    setTooltip(null);
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                } else {
                    // Izoh: Amal bajariladi.
                    setText(item);
                    // Izoh: Amal bajariladi.
                    setTextOverrun(OverrunStyle.ELLIPSIS);
                    // Izoh: Amal bajariladi.
                    setWrapText(false);
                    // Izoh: Amal bajariladi.
                    tooltip.setText(item);
                    // Izoh: Amal bajariladi.
                    setTooltip(tooltip);
                }
            }
        });
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static Label placeholder(String key) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label label = new Label(LanguageManager.text(key));
        // Izoh: Amal bajariladi.
        label.getStyleClass().add("muted-text");
        // Izoh: Amal bajariladi.
        label.setWrapText(true);
        // Izoh: Natija qaytariladi.
        return label;
    }
}

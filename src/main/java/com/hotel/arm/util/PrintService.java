// Izoh: Paket nomi belgilanadi.
package com.hotel.arm.util;

// Izoh: Kerakli kutubxona ulanadi.
import javafx.application.Platform;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.geometry.Insets;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.geometry.Pos;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.print.PageLayout;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.print.PrinterJob;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.Node;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.Parent;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.Scene;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Alert;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Button;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.Label;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.control.ScrollPane;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.BorderPane;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.GridPane;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.HBox;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.Priority;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.StackPane;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.layout.VBox;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.paint.Color;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.text.Font;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.text.FontWeight;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.scene.transform.Scale;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.stage.Modality;
// Izoh: Kerakli kutubxona ulanadi.
import javafx.stage.Stage;
// Izoh: Kerakli kutubxona ulanadi.
import com.hotel.arm.HotelApp;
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
import java.io.IOException;
// Izoh: Kerakli kutubxona ulanadi.
import java.math.BigDecimal;
// Izoh: Kerakli kutubxona ulanadi.
import java.nio.charset.StandardCharsets;
// Izoh: Kerakli kutubxona ulanadi.
import java.nio.file.Files;
// Izoh: Kerakli kutubxona ulanadi.
import java.nio.file.Path;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDate;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.LocalDateTime;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.format.DateTimeFormatter;
// Izoh: Kerakli kutubxona ulanadi.
import java.time.temporal.ChronoUnit;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.ArrayList;
// Izoh: Kerakli kutubxona ulanadi.
import java.util.List;

/**
 * Guest kartasi va to'lov hisobini yagona uslubda ko'rish, eksport qilish va chop etish yordamchisi.
 */
// Izoh: Sinf yoki tuzilma e`lon qilinadi.
public final class PrintService {
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final double A4_WIDTH = 794;
    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    private static final double A4_MIN_HEIGHT = 1123;
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static final DateTimeFormatter FILE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private PrintService() {
    }

    // Izoh: Maydon yoki a`zo e`lon qilinadi.
    public static void printGuestCard(Guest guest, Room room, Stay stay,
                                             // Izoh: Ushbu qator kod oqimini belgilaydi.
                                             Booking booking, List<BillLine> services) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate start = booking == null ? null : booking.getStartDate();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        LocalDate end = booking == null ? null : booking.getEndDate();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        long days = (start == null || end == null)
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                ? 1
                // Izoh: Amal bajariladi.
                : Math.max(1, ChronoUnit.DAYS.between(start, end));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        DocumentModel model = new DocumentModel(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LanguageManager.text("print.card.title"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LanguageManager.text("btn.print_card"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "guest_card",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                List.of(
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        new DocumentSection(
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                LanguageManager.text("print.card.guest.section"),
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                List.of(
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("guest.name"), LookupValues.cleanValue(guest.getFullName())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("guest.passport"), LookupValues.cleanValue(guest.getPassportData())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("guest.phone"), LookupValues.cleanValue(guest.getPhoneNumber()))
                                )
                        ),
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        new DocumentSection(
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                LanguageManager.text("print.card.room.section"),
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                List.of(
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("room.number"), String.valueOf(room.getRoomNumber())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("room.type"), LookupValues.localizeRoomType(room.getType())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("room.status"), LookupValues.localizeRoomStatus(room.getStatus()))
                                )
                        ),
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        new DocumentSection(
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                LanguageManager.text("print.card.stay.section"),
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                List.of(
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("booking.from"), formatDate(start)),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("booking.to"), formatDate(end)),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("print.card.duration"),
                                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                                days + " " + LanguageManager.text("print.card.nights")),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("stay.checkin"), formatDateTime(stay.getCheckInTime())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("print.card.daily_price"), formatMoney(room.getDailyPrice()))
                                )
                        ),
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        servicesSection(services)
                )
        );
        // Izoh: Amal bajariladi.
        showDocument(model);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    public static void printBillDocument(Stay stay, List<BillLine> lines, BigDecimal total) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<DocumentRow> lineList = new ArrayList<>();
        // Izoh: Takrorlash jarayoni boshlanadi.
        for (BillLine row : lines) {
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            lineList.add(new DocumentRow(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    row.getName(),
                    // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                    row.getQuantity() + " x " + formatMoney(row.getPrice()) + " = " + formatMoney(row.getTotal())
            ));
        }
        // Izoh: Amal bajariladi.
        lineList.add(new DocumentRow(LanguageManager.text("bill.total"), formatMoney(total)));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        DocumentModel model = new DocumentModel(
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LanguageManager.text("print.bill.title"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                LanguageManager.text("btn.print"),
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                "bill",
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                List.of(
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        new DocumentSection(
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                LanguageManager.text("print.bill.title"),
                                // Izoh: Ushbu qator kod oqimini belgilaydi.
                                List.of(
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("guest.name"), LookupValues.cleanValue(stay.getGuestFullName())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("guest.passport"), LookupValues.cleanValue(stay.getPassportData())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("room.number"), String.valueOf(stay.getRoomNumber())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("room.type"), LookupValues.localizeRoomType(stay.getRoomType())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("stay.checkin"), formatDateTime(stay.getCheckInTime())),
                                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                                        new DocumentRow(LanguageManager.text("stay.checkout"), formatDateTime(stay.getCheckOutTime()))
                                )
                        ),
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        new DocumentSection(LanguageManager.text("bill.services"), lineList)
                )
        );
        // Izoh: Amal bajariladi.
        showDocument(model);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static DocumentSection servicesSection(List<BillLine> services) {
        // Izoh: Shart tekshiriladi.
        if (services == null || services.isEmpty()) {
            // Izoh: Natija qaytariladi.
            return new DocumentSection(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    LanguageManager.text("bill.services"),
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    List.of(new DocumentRow(
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            LanguageManager.text("print.card.services.status"),
                            // Izoh: Ushbu qator kod oqimini belgilaydi.
                            LanguageManager.text("print.card.no_services")
                    ))
            );
        }

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        List<DocumentRow> lines = new ArrayList<>();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BigDecimal total = BigDecimal.ZERO;
        // Izoh: Takrorlash jarayoni boshlanadi.
        for (BillLine serviceItem : services) {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            total = total.add(serviceItem.getTotal());
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            lines.add(new DocumentRow(
                    // Izoh: Ushbu qator kod oqimini belgilaydi.
                    serviceItem.getName(),
                    // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
                    serviceItem.getQuantity() + " x " + formatMoney(serviceItem.getPrice()) + " = " + formatMoney(serviceItem.getTotal())
            ));
        }
        // Izoh: Amal bajariladi.
        lines.add(new DocumentRow(LanguageManager.text("bill.total"), formatMoney(total)));
        // Izoh: Natija qaytariladi.
        return new DocumentSection(LanguageManager.text("bill.services"), lines);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static VBox newPage(DocumentModel model) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        VBox page = new VBox(20);
        // Izoh: Amal bajariladi.
        page.setPrefWidth(A4_WIDTH);
        // Izoh: Amal bajariladi.
        page.setMinWidth(A4_WIDTH);
        // Izoh: Amal bajariladi.
        page.setMaxWidth(A4_WIDTH);
        // Izoh: Amal bajariladi.
        page.setMinHeight(A4_MIN_HEIGHT);
        // Izoh: Amal bajariladi.
        page.setStyle("-fx-background-color: white; -fx-border-color: #d9dde7; -fx-border-width: 1; -fx-padding: 42;");

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label title = new Label(model.title());
        // Izoh: Amal bajariladi.
        title.setWrapText(true);
        // Izoh: Amal bajariladi.
        title.setTextFill(Color.web("#111827"));
        // Izoh: Amal bajariladi.
        title.setFont(Font.font("Times New Roman", FontWeight.BOLD, 24));
        // Izoh: Amal bajariladi.
        page.getChildren().add(title);

        // Izoh: Takrorlash jarayoni boshlanadi.
        for (DocumentSection section : model.sections()) {
            // Izoh: Amal bajariladi.
            page.getChildren().add(section(section));
        }
        // Izoh: Amal bajariladi.
        page.getChildren().add(noteRow());
        // Izoh: Natija qaytariladi.
        return page;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static VBox section(DocumentSection section) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        VBox box = new VBox(12);
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        box.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e5e7eb; "
                // Izoh: Amal bajariladi.
                + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 18;");

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label header = new Label(section.title());
        // Izoh: Amal bajariladi.
        header.setTextFill(Color.web("#1a237e"));
        // Izoh: Amal bajariladi.
        header.setFont(Font.font("Times New Roman", FontWeight.BOLD, 18));
        // Izoh: Amal bajariladi.
        box.getChildren().add(header);

        // Izoh: Takrorlash jarayoni boshlanadi.
        for (DocumentRow row : section.lines()) {
            // Izoh: Amal bajariladi.
            box.getChildren().add(row(row.name(), row.value()));
        }
        // Izoh: Natija qaytariladi.
        return box;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static GridPane row(String name, String value) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        GridPane row = new GridPane();
        // Izoh: Amal bajariladi.
        row.setHgap(16);
        // Izoh: Amal bajariladi.
        row.setVgap(4);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label nameLabel = new Label(name + ":");
        // Izoh: Amal bajariladi.
        nameLabel.setMinWidth(220);
        // Izoh: Amal bajariladi.
        nameLabel.setTextFill(Color.web("#475569"));
        // Izoh: Amal bajariladi.
        nameLabel.setFont(Font.font("Times New Roman", FontWeight.BOLD, 14));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label valueLabel = createValueLabel(value);
        // Izoh: Amal bajariladi.
        GridPane.setHgrow(valueLabel, Priority.ALWAYS);

        // Izoh: Amal bajariladi.
        row.add(nameLabel, 0, 0);
        // Izoh: Amal bajariladi.
        row.add(valueLabel, 1, 0);
        // Izoh: Natija qaytariladi.
        return row;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static Label createValueLabel(String value) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label label = new Label(LookupValues.cleanValue(value));
        // Izoh: Amal bajariladi.
        label.setWrapText(true);
        // Izoh: Amal bajariladi.
        label.setTextFill(Color.web("#111827"));
        // Izoh: Amal bajariladi.
        label.setFont(Font.font("Times New Roman", 14));
        // Izoh: Natija qaytariladi.
        return label;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static HBox noteRow() {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label created = createValueLabel(
                // Izoh: Amal bajariladi.
                LanguageManager.text("print.card.generated_at") + ": " + formatDateTime(LocalDateTime.now()));
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label note = createValueLabel(LanguageManager.text("print.preview.note"));
        // Izoh: Amal bajariladi.
        note.setTextFill(Color.web("#5f6980"));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        VBox texts = new VBox(6, created, note);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        HBox row = new HBox(texts);
        // Izoh: Amal bajariladi.
        row.setAlignment(Pos.CENTER_LEFT);
        // Izoh: Amal bajariladi.
        row.setPadding(new Insets(6, 0, 0, 0));
        // Izoh: Natija qaytariladi.
        return row;
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static void showDocument(DocumentModel model) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        VBox page = newPage(model);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        ScrollPane scrollPane = new ScrollPane();
        // Izoh: Amal bajariladi.
        scrollPane.setFitToWidth(true);
        // Izoh: Amal bajariladi.
        scrollPane.setStyle("-fx-background: #eef2f8; -fx-background-color: #eef2f8;");

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        StackPane contentBox = new StackPane(page);
        // Izoh: Amal bajariladi.
        contentBox.setPadding(new Insets(24));
        // Izoh: Amal bajariladi.
        contentBox.setAlignment(Pos.TOP_CENTER);
        // Izoh: Amal bajariladi.
        contentBox.setStyle("-fx-background-color: #eef2f8;");
        // Izoh: Amal bajariladi.
        scrollPane.setContent(contentBox);

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Button closeButton = new Button(LanguageManager.text("btn.close"));
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Button exportButton = new Button(LanguageManager.text("btn.export"));
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Button printButton = new Button(model.printButtonText());

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Stage window = new Stage();
        // Izoh: Amal bajariladi.
        closeButton.setOnAction(event -> window.close());
        // Izoh: Amal bajariladi.
        exportButton.setOnAction(event -> exportDocument(model));
        // Izoh: Amal bajariladi.
        printButton.setOnAction(event -> printNode(page));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        HBox actions = new HBox(10, exportButton, closeButton, printButton);
        // Izoh: Amal bajariladi.
        actions.setAlignment(Pos.CENTER_RIGHT);
        // Izoh: Amal bajariladi.
        actions.setPadding(new Insets(14, 20, 20, 20));
        // Izoh: Amal bajariladi.
        actions.setStyle("-fx-background-color: white; -fx-border-color: #e5e7eb transparent transparent transparent;");

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Label title = new Label(LanguageManager.text("print.preview.title"));
        // Izoh: Amal bajariladi.
        title.setTextFill(Color.web("#111827"));
        // Izoh: Amal bajariladi.
        title.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        BorderPane rootNode = new BorderPane();
        // Izoh: Amal bajariladi.
        rootNode.setTop(title);
        // Izoh: Amal bajariladi.
        BorderPane.setMargin(title, new Insets(18, 20, 12, 20));
        // Izoh: Amal bajariladi.
        rootNode.setCenter(scrollPane);
        // Izoh: Amal bajariladi.
        rootNode.setBottom(actions);
        // Izoh: Amal bajariladi.
        rootNode.setStyle("-fx-background-color: #eef2f8;");

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Scene scene = new Scene(rootNode, 980, 920);
        // Izoh: Amal bajariladi.
        window.initModality(Modality.WINDOW_MODAL);
        // Izoh: Shart tekshiriladi.
        if (HotelApp.mainStage() != null) {
            // Izoh: Amal bajariladi.
            window.initOwner(HotelApp.mainStage());
        }
        // Izoh: Amal bajariladi.
        window.setTitle(LanguageManager.text("print.preview.title"));
        // Izoh: Amal bajariladi.
        window.setScene(scene);
        // Izoh: Amal bajariladi.
        window.show();

        // Izoh: Ushbu qator kod oqimini belgilaydi.
        Platform.runLater(() -> {
            // Izoh: Amal bajariladi.
            scrollPane.setVvalue(0);
            // Izoh: Amal bajariladi.
            window.toFront();
        });
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static void exportDocument(DocumentModel model) {
        // Izoh: Xavfli amal bajarishga tayyorlanadi.
        try {
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            Path folder = Path.of("exports");
            // Izoh: Amal bajariladi.
            Files.createDirectories(folder);
            // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
            Path file = folder.resolve(model.filePrefix() + "_" + FILE_FORMATTER.format(LocalDateTime.now()) + ".html");
            // Izoh: Amal bajariladi.
            Files.writeString(file, toHtml(model), StandardCharsets.UTF_8);
            // Izoh: Ushbu qator kod oqimini belgilaydi.
            UiAlerts.show(Alert.AlertType.INFORMATION,
                    // Izoh: Amal bajariladi.
                    LanguageManager.text("msg.success.export") + "\n" + file.toAbsolutePath());
        // Izoh: Ushbu qator kod oqimini belgilaydi.
        } catch (IOException error) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, LanguageManager.text("msg.error.export") + "\n" + error.getMessage());
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static String toHtml(DocumentModel model) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        StringBuilder html = new StringBuilder("""
                <!DOCTYPE html>
                <html lang="ru">
                <head>
                  <meta charset="UTF-8">
                  <title>__TITLE__</title>
                  <style>
                    body { font-family: "Times New Roman", serif; background: #eef2f8; margin: 0; padding: 24px; color: #111827; }
                    .page { width: 794px; min-height: 1123px; margin: 0 auto; background: #fff; border: 1px solid #d9dde7; padding: 42px; box-sizing: border-box; }
                    h1 { margin: 0 0 24px; font-size: 28px; color: #111827; }
                    .section { margin-bottom: 18px; border: 1px solid #e5e7eb; border-radius: 8px; padding: 18px; }
                    .section h2 { margin: 0 0 12px; font-size: 20px; color: #1a237e; }
                    .row { display: grid; grid-template-columns: 220px 1fr; gap: 16px; margin-bottom: 8px; }
                    .label { font-weight: 700; color: #475569; }
                    .footer { margin-top: 24px; color: #5f6980; font-size: 14px; }
                  </style>
                </head>
                <body>
                  <div class="page">
                    <h1>__TITLE__</h1>
                """.replace("__TITLE__", escapeHtml(model.title())));

        // Izoh: Takrorlash jarayoni boshlanadi.
        for (DocumentSection section : model.sections()) {
            // Izoh: Sinf yoki tuzilma e`lon qilinadi.
            html.append("<section class=\"section\">")
                    // Izoh: Amal bajariladi.
                    .append("<h2>").append(escapeHtml(section.title())).append("</h2>");
            // Izoh: Takrorlash jarayoni boshlanadi.
            for (DocumentRow row : section.lines()) {
                // Izoh: Sinf yoki tuzilma e`lon qilinadi.
                html.append("<div class=\"row\">")
                        // Izoh: Sinf yoki tuzilma e`lon qilinadi.
                        .append("<div class=\"label\">").append(escapeHtml(row.name())).append(":</div>")
                        // Izoh: Ushbu qator kod oqimini belgilaydi.
                        .append("<div>").append(escapeHtml(LookupValues.cleanValue(row.value()))).append("</div>")
                        // Izoh: Amal bajariladi.
                        .append("</div>");
            }
            // Izoh: Amal bajariladi.
            html.append("</section>");
        }

        // Izoh: Sinf yoki tuzilma e`lon qilinadi.
        html.append("<div class=\"footer\">")
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .append(escapeHtml(LanguageManager.text("print.card.generated_at")))
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .append(": ")
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .append(escapeHtml(formatDateTime(LocalDateTime.now())))
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .append("<br>")
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .append(escapeHtml(LanguageManager.text("print.preview.note")))
                // Izoh: Amal bajariladi.
                .append("</div></div></body></html>");
        // Izoh: Natija qaytariladi.
        return html.toString();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static void printNode(Node node) {
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        PrinterJob job = PrinterJob.createPrinterJob();
        // Izoh: Shart tekshiriladi.
        if (job == null) {
            // Izoh: Amal bajariladi.
            UiAlerts.show(Alert.AlertType.ERROR, LanguageManager.text("msg.error.printer"));
            // Izoh: Amal bajariladi.
            return;
        }
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean shouldContinue = HotelApp.mainStage() == null || job.showPrintDialog(HotelApp.mainStage());
        // Izoh: Shart tekshiriladi.
        if (!shouldContinue) {
            // Izoh: Amal bajariladi.
            return;
        }

        // Izoh: Shart tekshiriladi.
        if (node instanceof Parent parent) {
            // Izoh: Amal bajariladi.
            parent.applyCss();
            // Izoh: Amal bajariladi.
            parent.layout();
        }

        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        PageLayout page = job.getJobSettings().getPageLayout();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double width = node.getBoundsInParent().getWidth();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double height = node.getBoundsInParent().getHeight();
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        double scaleValue = Math.min(1.0, Math.min(page.getPrintableWidth() / width, page.getPrintableHeight() / height));
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        Scale scale = new Scale(scaleValue, scaleValue);
        // Izoh: Amal bajariladi.
        node.getTransforms().add(scale);
        // Izoh: Qiymat o`rnatiladi yoki hisoblanadi.
        boolean result = job.printPage(page, node);
        // Izoh: Amal bajariladi.
        node.getTransforms().remove(scale);
        // Izoh: Shart tekshiriladi.
        if (result) {
            // Izoh: Amal bajariladi.
            job.endJob();
        }
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static String formatDate(LocalDate date) {
        // Izoh: Natija qaytariladi.
        return date == null ? LanguageManager.text("details.none") : DATE_FORMATTER.format(date);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static String formatDateTime(LocalDateTime time) {
        // Izoh: Natija qaytariladi.
        return time == null ? LanguageManager.text("details.none") : DATE_TIME_FORMATTER.format(time);
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static String formatMoney(BigDecimal value) {
        // Izoh: Natija qaytariladi.
        return value == null ? LanguageManager.text("details.none") : value.toPlainString();
    }

    // Izoh: Metod yoki konstruktor e`lon qilinadi.
    private static String escapeHtml(String text) {
        // Izoh: Shart tekshiriladi.
        if (text == null) {
            // Izoh: Natija qaytariladi.
            return "";
        }
        // Izoh: Natija qaytariladi.
        return text
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .replace("&", "&amp;")
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .replace("<", "&lt;")
                // Izoh: Ushbu qator kod oqimini belgilaydi.
                .replace(">", "&gt;")
                // Izoh: Amal bajariladi.
                .replace("\"", "&quot;");
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private record DocumentModel(String title, String printButtonText,
                               // Izoh: Ushbu qator kod oqimini belgilaydi.
                               String filePrefix, List<DocumentSection> sections) {
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private record DocumentSection(String title, List<DocumentRow> lines) {
    }

    // Izoh: Sinf yoki tuzilma e`lon qilinadi.
    private record DocumentRow(String name, String value) {
    }
}

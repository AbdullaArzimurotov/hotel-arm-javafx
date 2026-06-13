# Hotel Administrator ARM

Course project built with Java 17, JavaFX 17, JDBC, and PostgreSQL for automating hotel administrator workflows.

## Features

- JavaFX FXML interface with `RU / UZ` localization.
- Modules: `Rooms`, `Guests`, `Booking`, `Check-in`, `Services`, `Checkout and billing`, `Administrator profile`.
- Booking history filtering by status, guest name, passport, and room number.
- Checkout history filtering by guest data and date range.
- Print preview and HTML export for guest cards and bills.
- Service layer for booking, check-in, checkout, and billing rules.
- Administrator profile editing: login, display name, password, and photo.
- Unit tests for booking, check-in, checkout, billing, and password hashing.

## Project Structure

- `src/main/java/com/hotel/arm/controller` - JavaFX controllers.
- `src/main/java/com/hotel/arm/dao` - JDBC data access classes.
- `src/main/java/com/hotel/arm/service` - business logic services.
- `src/main/java/com/hotel/arm/model` - data models.
- `src/main/java/com/hotel/arm/util` - printing, alerts, lookup values, and i18n helpers.
- `src/main/resources/fxml` - JavaFX screens.
- `src/main/resources/i18n` - Russian and Uzbek UI localization.
- `schema.sql` - PostgreSQL schema and demo data.

## Database Setup

1. Open `pgAdmin4` and connect to PostgreSQL.
2. Create a database named `hotel_arm`.
3. Open `Query Tool` for `hotel_arm`.
4. Run `schema.sql` from the project root.
5. The script creates tables, functions, the application role, and demo data.

Default administrator credentials:

```text
Login: hotel_admin
Password: hotel2026
```

Default PostgreSQL connection:

```text
jdbc:postgresql://localhost:5432/hotel_arm
```

Override the database URL if needed:

```bash
-Dhotel.db.url=jdbc:postgresql://localhost:5432/YOUR_DATABASE
```

or through an environment variable:

```bash
HOTEL_DB_URL=jdbc:postgresql://localhost:5432/YOUR_DATABASE
```

Default technical database user:

```text
User: hotel_admin
Password: hotel2026
```

The login window checks administrator credentials from the `admin_profiles` table.

## Running

Run tests:

```bash
mvn test
```

Run the JavaFX application:

```bash
mvn javafx:run
```

Main launcher:

```text
com.hotel.arm.Launcher
```

The app opens in Russian by default and keeps the `RU / UZ` language switch in the interface.

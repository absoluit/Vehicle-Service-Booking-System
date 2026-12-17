# Final_Fall2026_TeaganCouto
## Vehicle Service Booking System

A JavaFX desktop application for a vehicle service centre. A service advisor can book customer appointments and view saved bookings.

## Features

- Booking form and records table (BorderPane and GridPane layouts)
- Saves and retrieves bookings with JDBC, `PreparedStatement` and try-with-resources
- Input validation and readable error messages
- Database work on a background thread (`Runnable`, `Platform.runLater()`)

## Requirements

- JDK 25
- JavaFX SDK 25
- MySQL Server
- MySQL Connector/J (JAR)
- IntelliJ IDEA (no Maven or Gradle)

## Setup

### 1. Database

Run `database/vehicle_service_db.sql` in MySQL Workbench. It creates the `vehicle_service_db` database and the `service_booking` table.

### 2. Database login

Open `src/dao/DatabaseConnection.java` and set the username and password to your own MySQL login.

### 3. Project settings

1. Open the project in IntelliJ.
2. In **File > Project Structure > Project**, set the SDK and language level to 25.
3. In **Project Structure > Libraries**, add the JavaFX SDK `lib` folder and the MySQL Connector/J JAR.

### 4. VM options

In **Run > Edit Configurations**, select `Main`, choose **Modify options > Add VM options**, and add this with your own JavaFX path:

```
--module-path "C:\path\to\javafx-sdk-25\lib" --add-modules javafx.controls,javafx.fxml
```

## Run

Run `src/Main.java`.

## Usage

1. Fill in all fields and click **Book Service**.
2. Click **View Bookings** to display saved bookings.

## Project Structure

```
database/            SQL script
src/
  Main.java          Application entry point
  controller/        UI and event handling
  service/           Validation and error handling
  dao/               Database connection and queries
  model/             Booking data class
  task/              Runnable background task
```
 
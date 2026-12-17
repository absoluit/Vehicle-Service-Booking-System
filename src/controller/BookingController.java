package controller;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import model.ServiceBooking;
import service.BookingException;
import service.BookingService;
import task.BookingTask;

import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

public class BookingController {
    private final Stage stage;
    private final BookingService service = new BookingService();

    private final TextField customerIdField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField registrationField = new TextField();
    private final TextField modelField = new TextField();
    private final ComboBox<String> serviceBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<String> timeBox = new ComboBox<>();
    private final Button bookButton = new Button("Book Service");
    private final Button viewButton = new Button("View Bookings");
    private final TableView<ServiceBooking> table = new TableView<>();
    private final Label statusLabel = new Label("Ready");

    public BookingController(Stage stage) {
        this.stage = stage;
    }

    public void show() {
        serviceBox.getItems().addAll("Oil change", "Tire Service", "Brake Inspection", "General Maintenance");
        timeBox.getItems().addAll("09:00", "10:00", "11:00", "12:00", "13:00", "14:00", "15:00", "16:00");
        datePicker.setEditable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(0, 15, 0, 0));
        form.addRow(0, new Label("Customer ID:"), customerIdField);
        form.addRow(1, new Label("Customer Name:"), nameField);
        form.addRow(2, new Label("Phone Number:"), phoneField);
        form.addRow(3, new Label("Registration No:"), registrationField);
        form.addRow(4, new Label("Make and Model:"), modelField);
        form.addRow(5, new Label("Service Type:"), serviceBox);
        form.addRow(6, new Label("Appointment Date:"), datePicker);
        form.addRow(7, new Label("Appointment Time:"), timeBox);
        form.add(new HBox(10, bookButton, viewButton), 1, 8);

        table.getColumns().add(column("ID", ServiceBooking::getBookingId));
        table.getColumns().add(column("Customer ID", ServiceBooking::getCustomerId));
        table.getColumns().add(column("Name", ServiceBooking::getCustomerName));
        table.getColumns().add(column("Phone", ServiceBooking::getPhoneNumber));
        table.getColumns().add(column("Registration", ServiceBooking::getVehicleRegistration));
        table.getColumns().add(column("Vehicle", ServiceBooking::getVehicleModel));
        table.getColumns().add(column("Service", ServiceBooking::getServiceType));
        table.getColumns().add(column("Date", ServiceBooking::getAppointmentDate));
        table.getColumns().add(column("Time", ServiceBooking::getAppointmentTime));
        table.setPlaceholder(new Label("No bookings to show."));

        bookButton.setOnAction(e -> handleBook());
        viewButton.setOnAction(e -> loadBookings("Bookings loaded."));

        Label title = new Label("Vehicle Service Booking System");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setTop(title);
        root.setLeft(form);
        root.setCenter(table);
        root.setBottom(statusLabel);
        BorderPane.setMargin(title, new Insets(0, 0, 15, 0));
        BorderPane.setMargin(statusLabel, new Insets(15, 0, 0, 0));

        stage.setTitle("Vehicle Service Booking System");
        stage.setScene(new Scene(root, 1150, 500));
        stage.show();
    }

    // ACTIONS ACTIONS ACTIONS ACTIONS ACTIONS ACTIONS ACTIONS ACTIONS ACTIONS

    private void handleBook() {
        ServiceBooking booking;
        try {
            booking = BookingService.createBooking(
                    customerIdField.getText(), nameField.getText(), phoneField.getText(),
                    registrationField.getText(), modelField.getText(), serviceBox.getValue(),
                    datePicker.getValue(), timeBox.getValue());
        } catch (BookingException e) {
            setStatus(e.getMessage(), "red");
            return;
        }

        runAsync("Saving booking...",
                () -> {
                    service.book(booking);
                    return null;
                },
                result -> {
                    clearForm();
                    loadBookings("Booking saved.");
                });
    }

    private void loadBookings(String successMessage) {
        runAsync("Loading bookings...",
                service::getBookings,
                bookings -> {
                    table.setItems(FXCollections.observableArrayList(bookings));
                    setStatus(successMessage, "green");
                });
    }

    // HELPERS HELPERS HELPERS HELPERS HELPERS HELPERS HELPERS HELPERS HELPERS

    private <T> void runAsync(String message, Callable<T> work, Consumer<T> onSuccess) {
        setBusy(true);
        setStatus(message, "black");

        BookingTask<T> task = new BookingTask<>(work,
                result -> {
                    setBusy(false);
                    onSuccess.accept(result);
                },
                error -> {
                    setBusy(false);
                    setStatus(error, "red");
                });

        Thread thread = new Thread(task, "booking-worker");
        thread.setDaemon(true);
        thread.start();
    }

    private TableColumn<ServiceBooking, Object> column(String title, Function<ServiceBooking, Object> getter) {
        TableColumn<ServiceBooking, Object> col = new TableColumn<>(title);
        col.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
        return col;
    }

    private void setBusy(boolean busy) {
        bookButton.setDisable(busy);
        viewButton.setDisable(busy);
    }

    private void setStatus(String text, String color) {
        statusLabel.setText(text);
        statusLabel.setStyle("-fx-text-fill: " + color + ";");
    }

    private void clearForm() {
        customerIdField.clear();
        nameField.clear();
        phoneField.clear();
        registrationField.clear();
        modelField.clear();
        serviceBox.setValue(null);
        datePicker.setValue(null);
        timeBox.setValue(null);
    }
}

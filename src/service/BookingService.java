package service;

import dao.BookingDao;
import model.ServiceBooking;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class BookingService {
    private final BookingDao bookingDao = new BookingDao();

    public static ServiceBooking createBooking(String customerId, String name, String phone,
                                               String registration, String vehicleModel,
                                               String serviceType, LocalDate date, String time)
        throws BookingException {
        customerId = required(customerId, "Customer ID", 20);
        name = required(name, "Customer name", 100);
        phone = required(phone, "Phone number", 20);
        registration = required(registration, "Vehicle registration", 20);
        vehicleModel = required(vehicleModel, "Vehicle make and model", 100);

        String digits = phone.replaceAll("\\D", "");
        if (!phone.matches("\\+?[0-9() -]+") || digits.length() < 7 || digits.length() > 15) {
            throw new BookingException("Enter a valid phone number (7 to 15 digits).");
        }
        if (!registration.matches("[A-Za-z0-9][A-Za-z0-9 -]+")) {
            throw new BookingException("Registration may only contain letters, numbers, spaces and hyphens.");
        }
        if (serviceType == null) {
            throw new BookingException("Please select a service type.");
        }
        if (date == null) {
            throw new BookingException("Please select a valid appointment date.");
        }
        if (date.isBefore(LocalDate.now())) {
            throw new BookingException("Appointment date cannot be in the past.");
        }
        if (time == null) {
            throw new BookingException("Please select an appointment time.");
        }
        return new ServiceBooking(0, customerId, name, phone, registration.toUpperCase(),
                vehicleModel, serviceType, date, time);
    }

    private static String required(String value, String field, int maxLength) throws BookingException {
        if (value == null || value.trim().isEmpty()) {
            throw new BookingException(field + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BookingException(field + " must be " + maxLength + " characters or fewer.");
        }
        return trimmed;
    }

    public void book(ServiceBooking booking) throws BookingException {
        try {
            bookingDao.insert(booking);
        } catch (SQLException e) {
            throw new BookingException("There was an issue connecting to the database. Please try again.", e);
        }
    }

    public List<ServiceBooking> getBookings() throws BookingException {
        try {
            return bookingDao.findAll();
        } catch (SQLException e) {
            throw new BookingException("Could not load booking. Check the database connection.", e);
        }
    }
}

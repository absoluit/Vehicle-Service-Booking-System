package dao;

import model.ServiceBooking;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BookingDao {
    public void insert(ServiceBooking p) throws SQLException {
        String sql = "INSERT INTO service_booking (customer_id, customer_name, phone_number, " +
                "vehicle_registration, vehicle_model, service_type, appointment_date, appointment_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getCustomerId());
            ps.setString(2, p.getCustomerName());
            ps.setString(3, p.getPhoneNumber());
            ps.setString(4, p.getVehicleRegistration());
            ps.setString(5, p.getVehicleModel());
            ps.setString(6, p.getServiceType());
            ps.setDate(7, Date.valueOf(p.getAppointmentDate()));
            ps.setString(8, p.getAppointmentTime());
            ps.executeUpdate();
        }
    }

    public List<ServiceBooking> findAll() throws SQLException {
        String sql = "SELECT * FROM service_booking ORDER BY appointment_date, appointment_time";
        List<ServiceBooking> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    private ServiceBooking mapRow(ResultSet rs) throws SQLException {
        return new ServiceBooking(
                rs.getInt("booking_id"),
                rs.getString("customer_id"),
                rs.getString("customer_name"),
                rs.getString("phone_number"),
                rs.getString("vehicle_registration"),
                rs.getString("vehicle_model"),
                rs.getString("service_type"),
                rs.getDate("appointment_date").toLocalDate(),
                rs.getString("appointment_time"));
    }
}

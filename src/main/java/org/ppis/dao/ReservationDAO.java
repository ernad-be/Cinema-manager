package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Reservation;
import org.ppis.models.Ticket;

public class ReservationDAO extends BaseDAO{

    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM Reservation";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Reservation reservation = new Reservation();
                reservation.setId(rs.getInt("id"));
                reservation.setDateTime(rs.getString("date_time"));
                reservation.setCustomerId(rs.getInt("customerId"));
                reservation.setEmployeeId(rs.getInt("employeeId"));
                reservation.setStatus(rs.getString("status"));
                reservations.add(reservation);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reservations;
    }

    public void insertReservation(Reservation reservation) {
        String sql = "INSERT INTO Reservation (date_time, status, employeeId, customerId) VALUES (?, ?, ?, ?)";

        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, reservation.getDateTime()); // format: "yyyy-MM-dd HH:mm"
            pstmt.setString(2, reservation.getStatus());

            // Handle optional employee (if null)
            if (reservation.getEmpolyeeId() != null)
                pstmt.setInt(3, reservation.getEmpolyeeId());
            else
                pstmt.setNull(3, java.sql.Types.INTEGER);

            pstmt.setInt(4, reservation.getCustomerId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        reservation.setId(generatedKeys.getInt(1));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void setStatus(int id, String status) {
        String sql = "UPDATE Reservation SET status = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Reservation> getReservationsByStatus(String status) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM Reservation WHERE status = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);) {

            pstmt.setString(1, status);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Reservation reservation = new Reservation();
                    reservation.setId(rs.getInt("id"));
                    reservation.setDateTime(rs.getString("date_time"));
                    reservation.setCustomerId(rs.getInt("customerId"));
                    reservation.setEmployeeId(rs.getInt("employeeId"));
                    reservation.setStatus(rs.getString("status"));
                    reservations.add(reservation);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return reservations;
    }

}
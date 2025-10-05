package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Ticket;


public class TicketDAO extends BaseDAO{

    public List<Ticket> getAllTickets() {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * From Ticket";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
                
            while (rs.next()) {
                Ticket ticket = new Ticket();
                ticket.setSeatNum(rs.getInt("seatNum"));
                ticket.setScreeningID(rs.getInt("screeningId"));
                ticket.setPrice(rs.getFloat("price"));
                ticket.setEmployeeId(rs.getInt("employeeId"));
                ticket.setReservationId(rs.getInt("reservationId"));
                tickets.add(ticket);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public Ticket getTicketByID(int seatNum, int screeningID) {
        Ticket ticket = null;
        String sql = "SELECT * FROM Ticket WHERE seatNum = ? AND screeningId = ?";

        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, seatNum);
            pstmt.setInt(2, screeningID);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    ticket = new Ticket();
                    ticket.setSeatNum(rs.getInt("seatNum"));
                    ticket.setScreeningID(rs.getInt("screeningId"));
                    ticket.setPrice(rs.getFloat("price"));
                    ticket.setEmployeeId(rs.getInt("employeeId"));
                    ticket.setReservationId(rs.getInt("reservationId"));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return ticket;
    }

    public boolean deleteTicketByID(int seatNum, int screeningID) {
        String sql = "DELETE FROM Ticket WHERE seatNum = ? AND screeningId = ?";

        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, seatNum);
            pstmt.setInt(2, screeningID);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0; // true if a ticket was deleted

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false; // false if something went wrong
    }

    public void insertTicket(Ticket ticket) {
        String sql = "INSERT OR IGNORE INTO Ticket (seatNum, screeningId, price, employeeId, reservationId) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, ticket.getSeatNum());
            pstmt.setInt(2, ticket.getScreeningID());
            pstmt.setFloat(3, ticket.getPrice());
            pstmt.setInt(4, ticket.getEmployeeId());
            // handle optional reservationId
            if (ticket.getReservationId() == null) {
                pstmt.setNull(5, java.sql.Types.INTEGER);
            } else {
                pstmt.setInt(5, ticket.getReservationId());
            }

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Ticket> getTicketsForScreening(int screeningID) {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * From Ticket WHERE screeningId = " + screeningID;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
                
            while (rs.next()) {
                Ticket ticket = new Ticket();
                ticket.setSeatNum(rs.getInt("seatNum"));
                ticket.setScreeningID(rs.getInt("screeningId"));
                ticket.setPrice(rs.getFloat("price"));
                ticket.setEmployeeId(rs.getInt("employeeId"));
                ticket.setReservationId(rs.getInt("reservationId"));
                tickets.add(ticket);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }

    public List<Ticket> getTicketsForReservation(int reservationID) {
        List<Ticket> tickets = new ArrayList<>();
        String sql = "SELECT * From Ticket WHERE reservationId = " + reservationID;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
                
            while (rs.next()) {
                Ticket ticket = new Ticket();
                ticket.setSeatNum(rs.getInt("seatNum"));
                ticket.setScreeningID(rs.getInt("screeningId"));
                ticket.setPrice(rs.getFloat("price"));
                ticket.setEmployeeId(rs.getInt("employeeId"));
                ticket.setReservationId(rs.getInt("reservationId"));
                tickets.add(ticket);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tickets;
    }



}

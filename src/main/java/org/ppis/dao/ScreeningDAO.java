package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Screening;

public class ScreeningDAO extends BaseDAO{

    public List<Screening> getAllScreenings() {
        List<Screening> screenings = new ArrayList<>();
        String sql = "SELECT * FROM Screening";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Screening screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
                screenings.add(screening);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screenings;
    }

    public List<Screening> getLatestScreenings(int limit) {
        List<Screening> screenings = new ArrayList<>();
        String sql = "SELECT * FROM Screening ORDER BY date_time DESC LIMIT " + limit;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Screening screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
                screenings.add(screening);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screenings;
    }

    public List<Screening> getTodaysScreenings() {
        List<Screening> screenings = new ArrayList<>();
        String sql = "SELECT * FROM Screening WHERE date(date_time) = date('now', 'localtime')";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Screening screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
                screenings.add(screening);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screenings;
    }

    public List<Screening> getUpcomingScreenings() {
        List<Screening> screenings = new ArrayList<>();
        String sql = "SELECT * FROM Screening WHERE date(date_time) > date('now', 'localtime')";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Screening screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
                screenings.add(screening);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screenings;
    }

    public Screening getScreeningById(int id) {
        Screening screening = null;
        String sql = "SELECT * FROM Screening WHERE id = " + id;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screening;
    }

    public void deleteScreening(Screening screening) {
        String sql = "DELETE FROM Screening WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, screening.getId());
            pstmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


    public void insertScreening(Screening screening) {
        String sql = "INSERT INTO Screening (date_time, movie_id, hall_id) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, screening.date_time); // assuming date_time is formatted as "yyyy-MM-dd HH:mm:ss"
            pstmt.setInt(2, screening.getMovie_id());
            pstmt.setInt(3, screening.getHall_id());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        screening.setId(generatedKeys.getInt(1)); // set the generated ID back to the object
                    }
                }
            }

            System.out.println("Screening inserted successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Screening> getFilteredScreenings(int movieId, int hallId, String lowerDate, String upperDate, String status) {
        List<Screening> screenings = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Screening WHERE 1=1");

        if (movieId != -1) {
            sql.append(" AND movie_id = ").append(movieId);
        }
        if (hallId != -1) {
            sql.append(" AND hall_id = ").append(hallId);
        }
        if (lowerDate != null) {
            sql.append(" AND date(date_time) >= date('").append(lowerDate).append("')");
        }
        if (upperDate != null) {
            sql.append(" AND date(date_time) <= date('").append(upperDate).append("')");
        }
        if (status != null && !status.isEmpty()) {
            if (status.equals("Upcoming")) {
                sql.append(" AND datetime(date_time) > datetime('now')");
            } else if (status.equals("Ongoing")) {
                sql.append(" AND datetime(date_time) <= datetime('now') AND datetime(date_time, '+' || (SELECT duration FROM Movie WHERE Movie.id = Screening.movie_id) || ' minutes') >= datetime('now')");
            } else if (status.equals("Completed")) {
                sql.append(" AND datetime(date_time, '+' || (SELECT duration FROM Movie WHERE Movie.id = Screening.movie_id) || ' minutes') < datetime('now')");
            }
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {

            while (rs.next()) {
                Screening screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
                screenings.add(screening);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screenings;
    }   

    public List<Screening> getScreeningsByHallID(Integer hallId) {
        List<Screening> screenings = new ArrayList<>();
        String sql = "SELECT * FROM Screening WHERE hall_id = " + hallId;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Screening screening = new Screening();
                screening.setId(rs.getInt("id"));
                screening.setDate_time(rs.getString("date_time"));
                screening.setMovie_id(rs.getInt("movie_id"));
                screening.setHall_id(rs.getInt("hall_id"));
                screenings.add(screening);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return screenings;
    }

    public Boolean isHallAvailable(int hallID, LocalDateTime start, LocalDateTime end) {
        String sql = """
            SELECT COUNT(*) FROM Screening s
            JOIN Movie m ON s.movie_id = m.id
            WHERE s.hall_id = ?
            AND datetime(s.date_time, '+' || m.duration || ' minutes') > ?
            AND s.date_time < ?
            """;

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        String startStr = start.format(formatter);
        String endStr = end.format(formatter);

        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, hallID);
            pstmt.setString(2, startStr); // new screening start
            pstmt.setString(3, endStr);   // new screening end

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println(count);
                    return count == 0; // true if hall is free
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false; // assume not available if error occurs
    }

}

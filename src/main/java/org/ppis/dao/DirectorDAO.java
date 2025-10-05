package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Director;


public class DirectorDAO extends BaseDAO{

    public List<Director> getAllDirectors() {
        List<Director> directors = new ArrayList<>();
        String sql = "SELECT * FROM Director";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Director director = new Director();
                director.setId(rs.getInt("id"));
                director.setName(rs.getString("name"));
                director.setSurname(rs.getString("surname"));
                directors.add(director);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return directors;
    }

    public Director getDirectorById(int id) {
        Director director = null;
        String sql = "SELECT * FROM Director WHERE id = " + id;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                director = new Director();
                director.setId(rs.getInt("id"));
                director.setName(rs.getString("name"));
                director.setSurname(rs.getString("surname"));
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return director;
    }

    public void insertDirector(Director director) {
        String sql = "INSERT OR IGNORE INTO Director (name, surname) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, director.getName());
            pstmt.setString(2, director.getSurname());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



}

package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Genre;

public class GenreDAO extends BaseDAO{

    public List<Genre> getAllGenres() {
        List<Genre> genres = new ArrayList<>();
        String sql = "SELECT * FROM Genre";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Genre genre = new Genre();
                genre.setId(rs.getInt("id"));
                genre.setName(rs.getString("name"));
                genres.add(genre);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return genres;
    }

    public Genre getGenreById(int id) {
        Genre genre = null;
        String sql = "SELECT * FROM Genre WHERE id = " + id;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                genre = new Genre();
                genre.setId(rs.getInt("id"));
                genre.setName(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return genre;
    }

    public void insertGenre(Genre genre) {
        String sql = "INSERT OR IGNORE INTO Genre (name, shortName) VALUES (?, ?)";

        try (Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, genre.getName());
            pstmt.setString(2, genre.getShortName());

            pstmt.executeUpdate();

            // Get auto-generated ID
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    genre.setId(generatedId); // update 
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}

package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Actor;

public class ActorsDAO extends BaseDAO{

    public List<Actor> getAllActors() {
        List<Actor> actors = new ArrayList<>();
        String sql = "SELECT * FROM Actor";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Actor actor = new Actor();
                actor.setId(rs.getInt("id"));
                actor.setName(rs.getString("name"));
                actor.setSurname(rs.getString("surname"));
                actor.setBirthDate(rs.getString("birthDate"));
                actors.add(actor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return actors;
    }

    public Actor getActorById(int id) {
        Actor actor = null;
        String sql = "SELECT * FROM Actor WHERE id = " + id;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                actor = new Actor();
                actor.setId(rs.getInt("id"));
                actor.setName(rs.getString("name"));
                actor.setSurname(rs.getString("surname"));
                actor.setBirthDate(rs.getString("birthDate"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return actor;
    }

    public List<Actor> getActorsByMovieId(int movieId) {
        List<Actor> actors = new ArrayList<>();
        String sql = "SELECT * " +
                     "FROM Actor a " +
                     "JOIN MovieActor ma ON a.id = ma.actorID " +
                     "WHERE ma.movieID = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, movieId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Actor actor = new Actor();
                actor.setId(rs.getInt("id"));
                actor.setName(rs.getString("name"));
                actor.setSurname(rs.getString("surname"));
                actor.setBirthDate(rs.getString("birthDate"));
                actors.add(actor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return actors;
    }

    public void insertActor(Actor actor) {
        String sql = "INSERT OR IGNORE INTO Actor (name, surname, birthDate) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, actor.getName());
            pstmt.setString(2, actor.getSurname());
            pstmt.setString(3, actor.getBirthDate());

            pstmt.executeUpdate();

            // Get auto-generated ID
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    actor.setId(generatedId); // update 
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}

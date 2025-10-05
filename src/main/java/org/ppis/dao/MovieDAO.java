package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Movie;

public class MovieDAO extends BaseDAO{

    public List<Movie> getAllMovies() {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM Movie";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Movie movie = new Movie();
                movie.setId(rs.getInt("id"));
                movie.setTitle(rs.getString("title"));
                movie.setDuration(rs.getInt("duration"));
                movie.setReleaseYear(rs.getInt("releaseYear"));
                movie.setGenreId(rs.getInt("genreId"));
                movie.setDistributorId(rs.getInt("distributorId"));
                movie.setDirectorId(rs.getInt("directorId"));
                movie.setPosterFileName(rs.getString("posterFileName"));
                movies.add(movie);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return movies;
    }

    public Movie getMovieById(int id) {
        Movie movie = null;
        String sql = "SELECT * FROM Movie WHERE id = " + id;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                movie = new Movie();
                movie.setId(rs.getInt("id"));
                movie.setTitle(rs.getString("title"));
                movie.setDuration(rs.getInt("duration"));
                movie.setReleaseYear(rs.getInt("releaseYear"));
                movie.setGenreId(rs.getInt("genreId"));
                movie.setDistributorId(rs.getInt("distributorId"));
                movie.setDirectorId(rs.getInt("directorId"));
                movie.setPosterFileName(rs.getString("posterFileName"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return movie;
    }

    public List<Movie> getFilteredMovies(int genreId, int distributorId) {
        List<Movie> movies = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM Movie WHERE 1=1");

        if (genreId != -1) {
            sql.append(" AND genreId = ").append(genreId);
        }
        if (distributorId != -1) {
            sql.append(" AND distributorId = ").append(distributorId);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {

            while (rs.next()) {
                Movie movie = new Movie();
                movie.setId(rs.getInt("id"));
                movie.setTitle(rs.getString("title"));
                movie.setDuration(rs.getInt("duration"));
                movie.setReleaseYear(rs.getInt("releaseYear"));
                movie.setGenreId(rs.getInt("genreId"));
                movie.setDistributorId(rs.getInt("distributorId"));
                movie.setDirectorId(rs.getInt("directorId"));
                movie.setPosterFileName(rs.getString("posterFileName"));
                movies.add(movie);
            }
        } catch (SQLException e) {
            e.printStackTrace();    
        }
        return movies;
    }

    public List<Movie> getFilteredMovies(int genreId, int distributorId, int actorId) {
        List<Movie> movies = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT m.* FROM Movie m");

        // Join with MovieActor if actor filter is applied
        if (actorId != -1) {
            sql.append(" JOIN MovieActor ma ON m.id = ma.movieID");
        }

        sql.append(" WHERE 1=1");

        if (genreId != -1) {
            sql.append(" AND m.genreId = ").append(genreId);
        }
        if (distributorId != -1) {
            sql.append(" AND m.distributorId = ").append(distributorId);
        }
        if (actorId != -1) {
            sql.append(" AND ma.actorID = ").append(actorId);
        }

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {

            while (rs.next()) {
                Movie movie = new Movie();
                movie.setId(rs.getInt("id"));
                movie.setTitle(rs.getString("title"));
                movie.setDuration(rs.getInt("duration"));
                movie.setReleaseYear(rs.getInt("releaseYear"));
                movie.setGenreId(rs.getInt("genreId"));
                movie.setDistributorId(rs.getInt("distributorId"));
                movie.setDirectorId(rs.getInt("directorId"));
                movie.setPosterFileName(rs.getString("posterFileName"));
                movies.add(movie);
            }
        } catch (SQLException e) {
            e.printStackTrace();    
        }

        return movies;
    }

    public List<Movie> getMoviesByGenre(int genreId) {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM Movie WHERE genreId = " + genreId;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Movie movie = new Movie();
                movie.setId(rs.getInt("id"));
                movie.setTitle(rs.getString("title"));
                movie.setDuration(rs.getInt("duration"));
                movie.setReleaseYear(rs.getInt("releaseYear"));
                movie.setGenreId(rs.getInt("genreId"));
                movie.setDistributorId(rs.getInt("distributorId"));
                movie.setDirectorId(rs.getInt("directorId"));
                movie.setPosterFileName(rs.getString("posterFileName"));
                movies.add(movie);
            }
        } catch (SQLException e) {
            e.printStackTrace();    
        }
        return movies;
    }

    public List<Movie> searchMoviesByName(String name) {
        List<Movie> movies = new ArrayList<>();
        String sql = "SELECT * FROM Movie WHERE title LIKE ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + name + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Movie movie = new Movie();
                    movie.setId(rs.getInt("id"));
                    movie.setTitle(rs.getString("title"));
                    movie.setDuration(rs.getInt("duration"));
                    movie.setReleaseYear(rs.getInt("releaseYear"));
                    movie.setGenreId(rs.getInt("genreId"));
                    movie.setDistributorId(rs.getInt("distributorId"));
                    movie.setDirectorId(rs.getInt("directorId"));
                    movie.setPosterFileName(rs.getString("posterFileName"));
                    movies.add(movie);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();    
        }
        return movies;
    }

    public void addMovie(Movie movie) {
        String sql = "INSERT INTO Movie (title, duration, releaseYear, genreId, distributorId, directorId, posterFileName) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, movie.getTitle());
            pstmt.setInt(2, movie.getDuration());
            pstmt.setInt(3, movie.getReleaseYear());
            pstmt.setInt(4, movie.getGenreId());
            pstmt.setInt(5, movie.getDistributorId());
            pstmt.setInt(6, movie.getDirectorId());
            pstmt.setString(7, movie.getPosterFileName());

            pstmt.executeUpdate();

            // Get auto-generated ID
            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    movie.setId(generatedId); // update Movie object
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateMovie(Movie movie) {
        String sql = """
            UPDATE Movie
            SET title = ?,
                duration = ?,
                releaseYear = ?,
                genreId = ?,
                distributorId = ?,
                directorId = ?,
                posterFileName = ?
            WHERE id = ?
            """;

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, movie.getTitle());
            pstmt.setInt(2, movie.getDuration());
            pstmt.setInt(3, movie.getReleaseYear());
            pstmt.setInt(4, movie.getGenreId());
            pstmt.setInt(5, movie.getDistributorId());
            pstmt.setInt(6, movie.getDirectorId());
            pstmt.setString(7, movie.getPosterFileName());
            pstmt.setInt(8, movie.getId());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setActors(Integer movieID, List<Integer> actorIDs) {
        String deleteSql = "DELETE FROM MovieActor WHERE movieID = ?";
        String insertSql = "INSERT INTO MovieActor (movieID, actorID) VALUES (?, ?)";

        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false); // Use transaction

            // First, delete existing actors for this movie
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, movieID);
                deleteStmt.executeUpdate();
            }

            // Then, insert new actor associations
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                for (Integer actorID : actorIDs) {
                    insertStmt.setInt(1, movieID);
                    insertStmt.setInt(2, actorID);
                    insertStmt.addBatch();
                }
                insertStmt.executeBatch();
            }

            conn.commit(); // Commit transaction

        } catch (SQLException e) {
            e.printStackTrace();
            try {
                // Rollback if something went wrong
                if (!getConnection().isClosed()) {
                    getConnection().rollback();
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

}

package org.ppis.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.ppis.models.Distributor;


public class DistributorDAO extends BaseDAO{

    public List<Distributor> getAllDistributors() {
        List<Distributor> distributors = new ArrayList<>();
        String sql = "SELECT * FROM Distributor";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Distributor distributor = new Distributor();
                distributor.setId(rs.getInt("id"));
                distributor.setName(rs.getString("name"));
                distributors.add(distributor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return distributors;
    }

    public Distributor getDistributorById(int id) {
        Distributor distributor = null;
        String sql = "SELECT * FROM Distributor WHERE id = " + id;

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                distributor = new Distributor();
                distributor.setId(rs.getInt("id"));
                distributor.setName(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();

        }
        return distributor;
    }

    public void insertDistributor(Distributor distributor) {
        String sql = "INSERT OR IGNORE INTO Distributor (name) VALUES (?)";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, distributor.getName());

            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

}

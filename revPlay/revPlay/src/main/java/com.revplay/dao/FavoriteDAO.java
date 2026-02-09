package com.revplay.dao;

import com.revplay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class FavoriteDAO {

    // Add favorite
    public boolean addFavorite(int userId, int songId) {

        String sql = "INSERT INTO favorites(user_id, song_id) VALUES(?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, songId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Already in favorites or error!");
            return false;
        }
    }


    // Remove favorite
    public boolean removeFavorite(int userId, int songId) {

        String sql = "DELETE FROM favorites WHERE user_id = ? AND song_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, songId);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // Get favorites (only song IDs) - OLD (keep)
    public List<Integer> getFavorites(int userId) {

        List<Integer> list = new ArrayList<>();

        String sql = "SELECT song_id FROM favorites WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(rs.getInt("song_id"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }


    // Get favorites with song details (NEW - JOIN)
    public ResultSet getFavoritesWithDetails(int userId) {

        String sql =
                "SELECT s.song_id, s.title, s.genre, s.duration, f.added_at " +
                        "FROM favorites f " +
                        "JOIN songs s ON f.song_id = s.song_id " +
                        "WHERE f.user_id = ?";

        try {

            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, userId);

            return ps.executeQuery();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

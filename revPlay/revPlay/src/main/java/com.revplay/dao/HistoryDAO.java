package com.revplay.dao;

import com.revplay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class HistoryDAO {

    // Add to listening history
    public boolean addHistory(int userId, int songId) {

        String sql = "INSERT INTO listening_history " +
                "(history_id, user_id, song_id, played_at) " +
                "VALUES (history_seq.NEXTVAL, ?, ?, SYSDATE)";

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

    // Get user history
    public ResultSet getUserHistory(int userId) {

        String sql =
                "SELECT s.song_id, s.title, s.genre, h.played_at " +
                        "FROM listening_history h " +
                        "JOIN songs s ON h.song_id = s.song_id " +
                        "WHERE h.user_id = ? " +
                        "ORDER BY h.played_at DESC";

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

    public ResultSet getRecentlyPlayed(int userId, int limit) {
        String sql = "SELECT s.song_id, s.title, s.genre, a.title AS album_name, ar.name AS artist_name, h.played_at " +
                "FROM listening_history h " +
                "JOIN songs s ON h.song_id = s.song_id " +
                "LEFT JOIN albums a ON s.album_id = a.album_id " +
                "LEFT JOIN artists ar ON s.artist_id = ar.artist_id " +
                "WHERE h.user_id = ? " +
                "ORDER BY h.played_at DESC " +
                "FETCH FIRST ? ROWS ONLY"; // Oracle syntax
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}

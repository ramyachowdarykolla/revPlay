package com.revplay.dao;

import com.revplay.model.Artist;
import com.revplay.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ArtistDAO {

    public boolean isArtistExists(int userId) {
        String sql = "SELECT COUNT(*) AS count FROM artists WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("count") > 0;

        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    public boolean createArtistProfile(int userId, String bio, String genre, String socialLinks) {
        String sql = "INSERT INTO artists(artist_id, user_id, bio, genre, social_links) " +
                "VALUES(artists_seq.NEXTVAL, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, bio);
            ps.setString(3, genre);
            ps.setString(4, socialLinks);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public Artist getArtistByUserId(int userId) {
        String sql = "SELECT * FROM artists WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Artist(
                        rs.getInt("artist_id"),
                        rs.getInt("user_id"),
                        rs.getString("bio"),
                        rs.getString("genre"),
                        rs.getString("social_links")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean updateArtistProfile(int userId, String bio, String genre, String social) {
        String sql = "UPDATE artists SET bio=?, genre=?, social_links=? WHERE user_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, bio);
            ps.setString(2, genre);
            ps.setString(3, social);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); return false; }
    }


        // Get current password by user ID
        public String getPasswordByUserId(int userId) {
            String password = null;
            String sql = "SELECT password FROM users WHERE user_id = ?"; // assuming artist is also in users table
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        password = rs.getString("password");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            return password;
        }

        // Update password
        public boolean updatePassword(int userId, String newPassword) {
            String sql = "UPDATE users SET password = ? WHERE user_id = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newPassword);
                ps.setInt(2, userId);
                int updated = ps.executeUpdate();
                return updated > 0;
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
        }

}



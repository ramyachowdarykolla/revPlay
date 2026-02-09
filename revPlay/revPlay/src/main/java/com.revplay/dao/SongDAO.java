package com.revplay.dao;

import com.revplay.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SongDAO {

    // Get all songs
    public ResultSet getAllSongs() {
        String sql = "SELECT s.song_id, s.title, s.genre, s.duration FROM songs s";
        try {
            Connection con = DBConnection.getConnection();
            return con.prepareStatement(sql).executeQuery();
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    // Get song by ID
    public ResultSet getSongById(int songId) {
        String sql = "SELECT * FROM songs WHERE song_id=?";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, songId);
            return ps.executeQuery();
        } catch (Exception e) { e.printStackTrace(); return null; }
    }

    // Increase play count
    public boolean increasePlayCount(int songId) {
        String sql = "UPDATE songs SET play_count=play_count+1 WHERE song_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, songId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }




    // Get songs by artist userId
    public ResultSet getSongsByArtistId(int userId) {
        String sql = "SELECT s.song_id, s.title, s.genre, s.play_count, a.title AS album_name " +
                "FROM songs s LEFT JOIN albums a ON s.album_id = a.album_id " +
                "WHERE s.artist_id=(SELECT artist_id FROM artists WHERE user_id=?)";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, userId);
            return ps.executeQuery();
        } catch (Exception e) { e.printStackTrace(); return null; }
    }


    // -------------------- UPDATE SONG --------------------
    public boolean updateSong(int songId, String title, String genre, int duration, String date) {
        String sql = "UPDATE songs SET title=?, genre=?, duration=?, release_date=TO_DATE(?, 'YYYY-MM-DD') WHERE song_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, genre);
            ps.setInt(3, duration);
            ps.setString(4, date);
            ps.setInt(5, songId);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // -------------------- DELETE SONG --------------------
    public boolean deleteSong(int songId) {
        String sql = "DELETE FROM songs WHERE song_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, songId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean addSong(int userId, int albumId, String title, String genre, int duration, String releaseDate) {
        String sql = "INSERT INTO songs(song_id, title, genre, duration, release_date, artist_id, album_id) " +
                "VALUES(songs_seq.NEXTVAL, ?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), " +
                "(SELECT artist_id FROM artists WHERE user_id=?), ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, genre);
            ps.setInt(3, duration);
            ps.setString(4, releaseDate);
            ps.setInt(5, userId); // used to fetch artist_id
            ps.setInt(6, albumId); // album_id FK

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    // ----------------- Favorites -----------------
    public ResultSet getSongFavorites(int songId) {
        String sql = "SELECT u.name AS username, f.added_at " +
                "FROM favorites f " +
                "JOIN users u ON f.user_id = u.user_id " +
                "WHERE f.song_id=?";
        try {
            Connection con = DBConnection.getConnection(); // <-- get connection here
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, songId);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ----------------- Check songs in album -----------------
    public boolean hasSongsInAlbum(int albumId) {
        String sql = "SELECT COUNT(*) AS total FROM songs WHERE album_id=?";
        try {
            Connection con = DBConnection.getConnection(); // <-- get connection here
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, albumId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt("total") > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }



}

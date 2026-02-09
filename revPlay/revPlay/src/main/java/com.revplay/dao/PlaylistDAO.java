package com.revplay.dao;

import com.revplay.model.Playlist;
import com.revplay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PlaylistDAO {

    // ---------------- CREATE PLAYLIST ----------------
    public boolean createPlaylist(Playlist playlist) {
        String sql = "INSERT INTO playlists (playlist_id, name, description, is_public, user_id, playlist_password) " +
                "VALUES (playlists_seq.NEXTVAL, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, playlist.getName());
            ps.setString(2, playlist.getDescription());
            ps.setString(3, playlist.isPublic() ? "Y" : "N");
            ps.setInt(4, playlist.getUserId());
            ps.setString(5, playlist.getPassword()); // null for public playlist
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- ADD SONG TO PLAYLIST (check exists) ----------------
    public boolean addSongToPlaylistIfNotExists(int playlistId, int songId) {
        String checkSql = "SELECT COUNT(*) AS cnt FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";
        String insertSql = "INSERT INTO playlist_songs (playlist_id, song_id) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement checkPs = con.prepareStatement(checkSql)) {

            checkPs.setInt(1, playlistId);
            checkPs.setInt(2, songId);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next() && rs.getInt("cnt") > 0) {
                System.out.println("Song already exists in this playlist!");
                return false;
            }

            try (PreparedStatement insertPs = con.prepareStatement(insertSql)) {
                insertPs.setInt(1, playlistId);
                insertPs.setInt(2, songId);
                insertPs.executeUpdate();
                return true;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- REMOVE SONG FROM PLAYLIST ----------------
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        String sql = "DELETE FROM playlist_songs WHERE playlist_id = ? AND song_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ps.setInt(2, songId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- VIEW MY PLAYLISTS ----------------
    public ResultSet getUserPlaylists(int userId) {
        String sql = "SELECT playlist_id, name, description, is_public FROM playlists WHERE user_id = ?";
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

    // Fetch all public playlists (yours + others)
    public ResultSet getPublicPlaylists() {
        String sql = "SELECT p.playlist_id, p.name, p.description, u.name AS owner_name " +
                "FROM playlists p " +
                "JOIN users u ON p.user_id = u.user_id " +
                "WHERE p.is_public = 'Y'"; // remove p.user_id <> ?
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ---------------- VIEW SONGS IN PLAYLIST ----------------
    public ResultSet getSongsInPlaylist(int playlistId) {
        String sql = "SELECT s.song_id, s.title, s.genre, a.title AS album_name, ar.name AS artist_name " +
                "FROM playlist_songs ps " +
                "JOIN songs s ON ps.song_id = s.song_id " +
                "LEFT JOIN albums a ON s.album_id = a.album_id " +
                "LEFT JOIN artists ar ON s.artist_id = ar.artist_id " +
                "WHERE ps.playlist_id = ?";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, playlistId);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ---------------- GET PLAYLIST INFO ----------------
    public ResultSet getPlaylistInfo(int playlistId) {
        String sql = "SELECT is_public, playlist_password, user_id FROM playlists WHERE playlist_id = ?";
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, playlistId);
            return ps.executeQuery();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ---------------- UPDATE PLAYLIST ----------------
    public boolean updatePlaylist(int playlistId, String name, String description, boolean isPublic, String password) {
        String sql = "UPDATE playlists SET name = ?, description = ?, is_public = ?, playlist_password = ? WHERE playlist_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, description);
            ps.setString(3, isPublic ? "Y" : "N");
            ps.setString(4, password);
            ps.setInt(5, playlistId);

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- DELETE PLAYLIST ----------------
    public boolean deletePlaylist(int playlistId, int userId) {
        String sql = "DELETE FROM playlists WHERE playlist_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------------- CHECK IF PLAYLIST HAS SONGS ----------------
    public boolean hasSongsInPlaylist(int playlistId) {
        String sql = "SELECT COUNT(*) AS cnt FROM playlist_songs WHERE playlist_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("cnt") > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // ---------------- REMOVE ALL SONGS FROM PLAYLIST ----------------
    public void removeAllSongsFromPlaylist(int playlistId) {
        String sql = "DELETE FROM playlist_songs WHERE playlist_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }



    // Check if playlist exists
    public boolean playlistExists(int playlistId) {
        String sql = "SELECT COUNT(*) AS cnt FROM playlists WHERE playlist_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, playlistId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("cnt") > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // Check if song exists
    public boolean songExists(int songId) {
        String sql = "SELECT COUNT(*) AS cnt FROM songs WHERE song_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, songId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("cnt") > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

}

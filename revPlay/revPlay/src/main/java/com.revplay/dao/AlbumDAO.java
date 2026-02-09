package com.revplay.dao;

import com.revplay.model.Album;
import com.revplay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AlbumDAO {

    // CREATE ALBUM
    public boolean createAlbum(int userId, String title, String releaseDate) {
        String sql = "INSERT INTO albums(album_id, title, release_date, artist_id) " +
                "VALUES(albums_seq.NEXTVAL, ?, TO_DATE(?, 'YYYY-MM-DD'), " +
                "(SELECT artist_id FROM artists WHERE user_id=?))";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, releaseDate);
            ps.setInt(3, userId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public boolean albumExists(int albumId, int artistId) {
        String sql = "SELECT COUNT(*) FROM albums WHERE album_id = ? AND artist_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, albumId);
            ps.setInt(2, artistId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0; // true if album exists and belongs to artist
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }




    // GET ALL ALBUMS BY ARTIST
    public List<Album> getAlbumsByArtist(int userId) {
        String sql = "SELECT * FROM albums WHERE artist_id=(SELECT artist_id FROM artists WHERE user_id=?)";
        List<Album> albums = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                albums.add(new Album(
                        rs.getInt("album_id"),
                        rs.getString("title"),
                        rs.getDate("release_date").toLocalDate()
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return albums;
    }

    // GET ALBUM BY ID
    public Album getAlbumById(int albumId) {
        String sql = "SELECT * FROM albums WHERE album_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, albumId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Album(
                        rs.getInt("album_id"),
                        rs.getString("title"),
                        rs.getDate("release_date").toLocalDate()
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // UPDATE ALBUM
    public boolean updateAlbum(int albumId, int userId, String title, String releaseDate) {
        String sql = "UPDATE albums SET title=?, release_date=TO_DATE(?, 'YYYY-MM-DD') " +
                "WHERE album_id=? AND artist_id=(SELECT artist_id FROM artists WHERE user_id=?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, title);
            ps.setString(2, releaseDate);
            ps.setInt(3, albumId);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    // DELETE ALBUM
    public boolean deleteAlbum(int albumId, int userId) {
        String sql = "DELETE FROM albums " +
                "WHERE album_id=? AND artist_id=(SELECT artist_id FROM artists WHERE user_id=?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, albumId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;

        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}

package com.revplay.dao;

import com.revplay.model.Song;
import com.revplay.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ContentDAO {

    // ---------------- SEARCH SONGS ----------------
    public List<Song> searchSongs(String keyword) {
        List<Song> songs = new ArrayList<>();

        // Updated query with artist and album names
        String sql = """
                SELECT s.song_id,
                       s.title,
                       s.genre,
                       a.title AS album_title,
                       ar.name AS artist_name
                FROM songs s
                JOIN albums a ON s.album_id = a.album_id
                JOIN artists ar ON s.artist_id = ar.artist_id
                WHERE LOWER(s.title) LIKE ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Song song = new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getString("album_title"),   // Album name
                        rs.getString("artist_name")    // Artist name
                );
                songs.add(song);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return songs;
    }

    // ------------- SEARCH ARTISTS ----------------
    public List<String> searchArtists(String keyword) {
        List<String> artists = new ArrayList<>();
        String sql = "SELECT name FROM artists WHERE LOWER(name) LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                artists.add(rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return artists;
    }

    // ------------- SEARCH ALBUMS ----------------
    public List<String> searchAlbums(String keyword) {
        List<String> albums = new ArrayList<>();
        String sql = "SELECT title FROM albums WHERE LOWER(title) LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                albums.add(rs.getString("title"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return albums;
    }

    // ------------- SEARCH PLAYLISTS ----------------
    public List<String> searchPlaylists(String keyword) {
        List<String> playlists = new ArrayList<>();
        String sql = "SELECT name FROM playlists WHERE LOWER(name) LIKE ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword.toLowerCase() + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                playlists.add(rs.getString("name"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return playlists;
    }

    // ------------- BROWSE BY GENRE ----------------
    public List<Song> getByGenre(String genre) {
        List<Song> songs = new ArrayList<>();
        String sql = """
                SELECT s.song_id,
                       s.title,
                       s.genre,
                       a.title AS album_title,
                       ar.name AS artist_name
                FROM songs s
                JOIN albums a ON s.album_id = a.album_id
                JOIN artists ar ON s.artist_id = ar.artist_id
                WHERE LOWER(s.genre) = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, genre.toLowerCase());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Song song = new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getString("album_title"),  // Album name
                        rs.getString("artist_name")   // Artist name
                );
                songs.add(song);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return songs;
    }

    // ------------- BROWSE BY ARTIST ----------------
    public List<Song> getByArtist(String artistName) {
        List<Song> songs = new ArrayList<>();
        String sql = """
                SELECT s.song_id,
                       s.title,
                       s.genre,
                       a.title AS album_title,
                       ar.name AS artist_name
                FROM songs s
                JOIN albums a ON s.album_id = a.album_id
                JOIN artists ar ON s.artist_id = ar.artist_id
                WHERE LOWER(ar.name) = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, artistName.toLowerCase());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Song song = new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getString("album_title"),  // Album name
                        rs.getString("artist_name")   // Artist name
                );
                songs.add(song);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return songs;
    }

    // ------------- BROWSE BY ALBUM ----------------
    public List<Song> getByAlbum(String albumTitle) {
        List<Song> songs = new ArrayList<>();
        String sql = """
                SELECT s.song_id,
                       s.title,
                       s.genre,
                       a.title AS album_title,
                       ar.name AS artist_name
                FROM songs s
                JOIN albums a ON s.album_id = a.album_id
                JOIN artists ar ON s.artist_id = ar.artist_id
                WHERE LOWER(a.title) = ?
                """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, albumTitle.toLowerCase());
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Song song = new Song(
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getString("album_title"),  // Album name
                        rs.getString("artist_name")   // Artist name
                );
                songs.add(song);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return songs;
    }
}

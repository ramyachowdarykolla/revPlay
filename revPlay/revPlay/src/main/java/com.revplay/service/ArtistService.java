package com.revplay.service;

import com.revplay.dao.AlbumDAO;
import com.revplay.dao.ArtistDAO;
import com.revplay.dao.SongDAO;
import com.revplay.model.Album;
import com.revplay.model.User;
import com.revplay.model.Artist;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class ArtistService {

    private static final Logger logger = LogManager.getLogger(ArtistService.class);

    private Scanner sc = new Scanner(System.in);
    private ArtistDAO artistDAO = new ArtistDAO();
    private AlbumDAO albumDAO = new AlbumDAO();
    private SongDAO songDAO = new SongDAO();

    // -------------------- ARTIST PROFILE --------------------
    public void showArtistProfile(int userId) {
        try {
            Artist artist = artistDAO.getArtistByUserId(userId);
            if (artist != null) {
                logger.info("Displaying artist profile for userId={}", userId);
                System.out.println("\n=== Artist Profile ===");
                System.out.println("Bio    : " + artist.getBio());
                System.out.println("Genre  : " + artist.getGenre());
                System.out.println("Social : " + artist.getSocialLinks());
            } else {
                logger.warn("No artist profile found for userId={}", userId);
                System.out.println("No artist profile found!");
            }
        } catch (Exception e) {
            logger.error("Error displaying artist profile for userId={}", userId, e);
        }
    }

    private int getArtistId(int userId) {
        try {
            Artist artist = artistDAO.getArtistByUserId(userId);
            if (artist != null) return artist.getArtistId();
            else {
                logger.error("Artist profile not found for userId={}", userId);
                throw new RuntimeException("Artist profile not found for userId=" + userId);
            }
        } catch (Exception e) {
            logger.error("Error fetching artistId for userId={}", userId, e);
            throw e;
        }
    }

    public void updateArtistProfile(int userId) {
        try {
            System.out.println("\n=== Update Artist Profile ===");
            System.out.print("New Bio: ");
            String bio = sc.nextLine();
            System.out.print("New Genre: ");
            String genre = sc.nextLine();
            System.out.print("New Social Links: ");
            String links = sc.nextLine();

            boolean ok = artistDAO.updateArtistProfile(userId, bio, genre, links);
            if (ok) {
                logger.info("Artist profile updated for userId={}", userId);
                System.out.println("Artist profile updated!");
            } else {
                logger.warn("Failed to update artist profile for userId={}", userId);
                System.out.println("Failed to update profile!");
            }
        } catch (Exception e) {
            logger.error("Error updating artist profile for userId={}", userId, e);
        }
    }

    // -------------------- ALBUMS --------------------
    public void createAlbum(int userId) {
        try {
            System.out.println("\n=== Create Album ===");
            System.out.print("Album Title: ");
            String title = sc.nextLine();
            System.out.print("Release Date (yyyy-mm-dd): ");
            String date = sc.nextLine();

            boolean ok = albumDAO.createAlbum(userId, title, date);
            if (ok) {
                logger.info("Album '{}' created by userId={}", title, userId);
                System.out.println("Album created!");
            } else {
                logger.warn("Failed to create album '{}' for userId={}", title, userId);
                System.out.println("Failed to create album.");
            }
        } catch (Exception e) {
            logger.error("Error creating album for userId={}", userId, e);
        }
    }

    public void viewAlbums(int userId) {
        try {
            var albums = albumDAO.getAlbumsByArtist(userId);
            if (albums.isEmpty()) {
                logger.info("No albums found for userId={}", userId);
                System.out.println("No albums yet.");
                return;
            }
            System.out.println("\n=== My Albums ===");
            for (Album album : albums) {
                System.out.printf("ID: %d | Title: %s | Release: %s%n",
                        album.getAlbumId(),
                        album.getTitle(),
                        album.getReleaseDate());
            }
        } catch (Exception e) {
            logger.error("Error fetching albums for userId={}", userId, e);
        }
    }

    public void updateAlbum(int userId) {
        try {
            System.out.print("Enter Album ID to update: ");
            int albumId = Integer.parseInt(sc.nextLine());
            System.out.print("New Title: ");
            String title = sc.nextLine();
            System.out.print("New Release Date (yyyy-mm-dd): ");
            String date = sc.nextLine();

            boolean ok = albumDAO.updateAlbum(albumId, userId, title, date);
            if (ok) {
                logger.info("Album ID={} updated by userId={}", albumId, userId);
                System.out.println("Album updated!");
            } else {
                logger.warn("Failed to update album ID={} for userId={}", albumId, userId);
                System.out.println("Failed to update album.");
            }
        } catch (Exception e) {
            logger.error("Error updating album for userId={}", userId, e);
        }
    }

    public void deleteAlbum(int userId) {
        try {
            System.out.print("Enter Album ID to delete: ");
            int albumId = Integer.parseInt(sc.nextLine());

            if (songDAO.hasSongsInAlbum(albumId)) {
                logger.warn("Cannot delete album ID={} for userId={}; it has songs", albumId, userId);
                System.out.println("Cannot delete album! It still has songs. Delete songs first.");
                return;
            }

            boolean success = albumDAO.deleteAlbum(albumId, userId);
            if (success) {
                logger.info("Album ID={} deleted by userId={}", albumId, userId);
                System.out.println("Album deleted successfully!");
            } else {
                logger.warn("Failed to delete album ID={} for userId={}", albumId, userId);
                System.out.println("Failed to delete album.");
            }
        } catch (Exception e) {
            logger.error("Error deleting album for userId={}", userId, e);
        }
    }

    // -------------------- SONGS --------------------
    public void addSongsToAlbum(int userId) {
        int artistId = getArtistId(userId);
        int albumId = -1;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            while (albumId == -1) {
                System.out.print("Enter Album ID: ");
                String input = sc.nextLine();
                try {
                    int id = Integer.parseInt(input);
                    if (albumDAO.albumExists(id, artistId)) {
                        albumId = id;
                    } else {
                        logger.warn("Album ID {} does not belong to userId={}", id, userId);
                        System.out.println("Album ID not found or does not belong to you. Try again.");
                    }
                } catch (NumberFormatException e) {
                    logger.warn("Invalid album ID input for userId={}: {}", userId, input);
                    System.out.println("Invalid input. Please enter a numeric Album ID.");
                }
            }

            boolean adding = true;
            while (adding) {
                System.out.print("Enter Song Title: ");
                String title = sc.nextLine();
                System.out.print("Genre: ");
                String genre = sc.nextLine();

                int duration;
                while (true) {
                    System.out.print("Duration (seconds): ");
                    try {
                        duration = Integer.parseInt(sc.nextLine());
                        if (duration <= 0) System.out.println("Duration must be positive.");
                        else break;
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid duration! Please enter numeric.");
                    }
                }

                String date;
                while (true) {
                    System.out.print("Release Date (yyyy-mm-dd): ");
                    String dateInput = sc.nextLine();
                    try {
                        date = LocalDate.parse(dateInput, formatter).toString();
                        break;
                    } catch (DateTimeParseException e) {
                        System.out.println("Invalid date format! Use yyyy-mm-dd.");
                    }
                }

                boolean ok = songDAO.addSong(artistId, albumId, title, genre, duration, date);
                if (ok) {
                    logger.info("Song '{}' added to albumId={} by userId={}", title, albumId, userId);
                    System.out.println("Song added to album!");
                } else {
                    logger.warn("Failed to add song '{}' to albumId={} by userId={}", title, albumId, userId);
                    System.out.println("Failed to add song.");
                }

                System.out.print("Add another song to this album? (y/n): ");
                adding = sc.nextLine().equalsIgnoreCase("y");
            }

        } catch (Exception e) {
            logger.error("Error adding songs to album for userId={}", userId, e);
        }
    }

    public void viewArtistSongsStats(int userId) {
        try {
            Artist artist = artistDAO.getArtistByUserId(userId);
            if (artist == null) {
                logger.warn("No artist profile found for userId={}", userId);
                System.out.println("No artist profile found. Please create your profile first.");
                return;
            }

            try (ResultSet rs = songDAO.getSongsByArtistId(artist.getArtistId())) {
                System.out.println("\n=== My Songs & Stats ===");
                boolean found = false;
                while (rs != null && rs.next()) {
                    found = true;
                    System.out.printf("ID: %d | Title: %s | Genre: %s | Album: %s | Plays: %d%n",
                            rs.getInt("song_id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("album_name"),
                            rs.getInt("play_count"));
                }
                if (!found) System.out.println("No songs uploaded yet.");
            }
        } catch (Exception e) {
            logger.error("Error viewing artist songs for userId={}", userId, e);
        }
    }

    public void viewSongFavorites(int userId) {
        try (ResultSet rs = songDAO.getSongsByArtistId(getArtistId(userId))) {
            System.out.println("\n=== My Songs & Who Favorited ===");
            while (rs != null && rs.next()) {
                int songId = rs.getInt("song_id");
                System.out.printf("Song ID: %d | Title: %s | Plays: %d%n",
                        songId, rs.getString("title"), rs.getInt("play_count"));

                ResultSet favorites = songDAO.getSongFavorites(songId);
                while (favorites != null && favorites.next()) {
                    System.out.println(" - Favorited by: " + favorites.getString("username"));
                }
            }
        } catch (Exception e) {
            logger.error("Error viewing song favorites for userId={}", userId, e);
        }
    }

    // -------------------- ARTIST LOGIN --------------------
    public void handleArtist(User user) {
        try {
            Artist artist = artistDAO.getArtistByUserId(user.getUserId());
            if (artist == null) {
                logger.info("Creating artist profile for first-time login userId={}", user.getUserId());
                boolean created = artistDAO.createArtistProfile(user.getUserId(), "", "", "");
                if (created) logger.info("Artist profile created successfully for userId={}", user.getUserId());
                else logger.warn("Failed to create artist profile for userId={}", user.getUserId());
            }
        } catch (Exception e) {
            logger.error("Error handling artist login for userId={}", user.getUserId(), e);
        }
    }

    public void changePassword(int artistUserId) {
        try {
            System.out.print("Enter current password: ");
            String currentPw = sc.nextLine();
            String dbPw = artistDAO.getPasswordByUserId(artistUserId);
            if (!dbPw.equals(currentPw)) {
                logger.warn("Incorrect current password for userId={}", artistUserId);
                System.out.println("Current password is incorrect!");
                return;
            }

            System.out.print("Enter new password: ");
            String newPw = sc.nextLine().trim();
            System.out.print("Confirm new password: ");
            String confirmPw = sc.nextLine().trim();

            if (!newPw.equals(confirmPw)) {
                logger.warn("Password mismatch for userId={}", artistUserId);
                System.out.println("Passwords do not match!");
                return;
            }

            boolean success = artistDAO.updatePassword(artistUserId, newPw);
            if (success) logger.info("Password changed successfully for userId={}", artistUserId);
            else logger.warn("Failed to change password for userId={}", artistUserId);

            System.out.println(success ? "Password changed successfully!" : "Failed to change password.");
        } catch (Exception e) {
            logger.error("Error changing password for userId={}", artistUserId, e);
        }
    }
}

package com.revplay.service;

import com.revplay.dao.AlbumDAO;
import com.revplay.dao.FavoriteDAO;
import com.revplay.dao.HistoryDAO;
import com.revplay.dao.SongDAO;
import com.revplay.model.Album;
import com.revplay.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.ResultSet;
import java.util.List;
import java.util.Scanner;

public class SongService {

    private static final Logger logger = LogManager.getLogger(SongService.class);

    private final SongDAO songDAO = new SongDAO();
    private final FavoriteDAO favoriteDAO = new FavoriteDAO();
    private final HistoryDAO historyDAO = new HistoryDAO();
    private final Scanner sc = new Scanner(System.in);

    // ---------------- USER OPERATIONS ----------------

    public void songMenu(User user) {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n=== SONG MENU ===");
            System.out.println("1. View All Songs");
            System.out.println("2. Play Song");
            System.out.println("3. Back to Main Menu");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> viewAllSongs();
                case "2" -> playSong(user);
                case "3" -> exit = true;
                default -> {
                    System.out.println("Invalid choice!");
                    logger.warn("Invalid song menu choice: {}", choice);
                }
            }
        }
    }

    public void viewAllSongs() {
        logger.info("Fetching all songs");
        try (ResultSet rs = songDAO.getAllSongs()) {
            System.out.println("\n=== ALL SONGS ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                System.out.printf("ID: %d | Title: %s | Genre: %s | Duration: %d sec%n",
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getInt("duration"));
            }
            if (!found) {
                System.out.println("No songs found.");
                logger.warn("No songs found in database");
            }
        } catch (Exception e) {
            logger.error("Error fetching all songs", e);
        }
    }

    public void playSong(User user) {
        System.out.print("Enter Song ID to play: ");
        int songId = Integer.parseInt(sc.nextLine());
        logger.info("User [{}] is trying to play song ID [{}]", user.getUserId(), songId);

        try (ResultSet rs = songDAO.getSongById(songId)) {
            if (rs == null || !rs.next()) {
                System.out.println("Song not found!");
                logger.warn("Song ID [{}] not found", songId);
                return;
            }

            String title = rs.getString("title");
            System.out.println("\n▶ Now Playing: " + title);
            logger.info("Playing song [{}]", title);

            songDAO.increasePlayCount(songId);
            logger.info("Increased play count for song [{}]", title);

            historyDAO.addHistory(user.getUserId(), songId);
            logger.info("Added song [{}] to history for user [{}]", title, user.getUserId());

            playerControls();
        } catch (Exception e) {
            logger.error("Error playing song ID [{}]", songId, e);
        }
    }

    private void playerControls() {
        boolean exit = false;
        boolean paused = false;
        boolean repeat = false;

        while (!exit) {
            System.out.println("\n=== PLAYER CONTROLS ===");
            System.out.println("1. Pause");
            System.out.println("2. Resume");
            System.out.println("3. Skip");
            System.out.println("4. Repeat ON/OFF");
            System.out.println("5. Stop & Back");

            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> {
                    paused = true;
                    System.out.println("⏸ Paused...");
                    logger.info("Player paused");
                }
                case "2" -> {
                    if (paused) {
                        paused = false;
                        System.out.println("▶ Playing...");
                        logger.info("Player resumed");
                    } else {
                        System.out.println("Already playing!");
                        logger.warn("Player already playing");
                    }
                }
                case "3" -> {
                    System.out.println("⏭ Skipping to next song...");
                    if (repeat) {
                        System.out.println("🔁 Repeat is ON, replaying current song.");
                        logger.info("Repeat is ON, replaying song");
                    } else {
                        exit = true;
                        logger.info("Skipped song, exiting player controls");
                    }
                }
                case "4" -> {
                    repeat = !repeat;
                    System.out.println(repeat ? "🔁 Repeat ON" : "🔁 Repeat OFF");
                    logger.info("Repeat set to {}", repeat);
                }
                case "5" -> {
                    System.out.println("⏹ Stopped. Back to menu.");
                    exit = true;
                    logger.info("Player stopped");
                }
                default -> {
                    System.out.println("Invalid choice!");
                    logger.warn("Invalid player control input: {}", choice);
                }
            }

            if (!exit && repeat && !paused) {
                System.out.println("🎶 Replaying current song...");
            }
        }
    }

    // ---------------- FAVORITES ----------------
    public void favoriteMenu(User user) {
        boolean back = false;

        while (!back) {
            System.out.println("\n=== FAVORITES MENU ===");
            System.out.println("1. Add Favorite");
            System.out.println("2. View Favorites");
            System.out.println("3. Remove Favorite");
            System.out.println("4. Back");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> addFavorite(user);
                case "2" -> viewFavorites(user);
                case "3" -> removeFavorite(user);
                case "4" -> back = true;
                default -> logger.warn("Invalid favorites menu choice: {}", choice);
            }
        }
    }

    private void addFavorite(User user) {
        System.out.print("Enter Song ID to add to favorites: ");
        int songId = Integer.parseInt(sc.nextLine());
        boolean ok = favoriteDAO.addFavorite(user.getUserId(), songId);
        System.out.println(ok ? "Added to favorites!" : "Already in favorites or failed!");
        logger.info("User [{}] added song [{}] to favorites: {}", user.getUserId(), songId, ok);
    }

    private void removeFavorite(User user) {
        System.out.print("Enter Song ID to remove from favorites: ");
        int songId = Integer.parseInt(sc.nextLine());
        boolean ok = favoriteDAO.removeFavorite(user.getUserId(), songId);
        System.out.println(ok ? "Removed from favorites!" : "Song not found");
        logger.info("User [{}] removed song [{}] from favorites: {}", user.getUserId(), songId, ok);
    }

    private void viewFavorites(User user) {
        logger.info("User [{}] viewing favorites", user.getUserId());
        try (ResultSet rs = favoriteDAO.getFavoritesWithDetails(user.getUserId())) {
            System.out.println("\n=== Your Favorite Songs ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                System.out.printf("ID: %d | Title: %s | Genre: %s | Duration: %d sec | Added: %s%n",
                        rs.getInt("song_id"),
                        rs.getString("title"),
                        rs.getString("genre"),
                        rs.getInt("duration"),
                        rs.getDate("added_at"));
            }
            if (!found) logger.warn("User [{}] has no favorites", user.getUserId());
        } catch (Exception e) {
            logger.error("Error viewing favorites for user [{}]", user.getUserId(), e);
        }
    }

    // ---------------- HISTORY ----------------
    public void viewHistory(User user) {
        logger.info("User [{}] viewing history", user.getUserId());
        try (ResultSet rs = historyDAO.getUserHistory(user.getUserId())) {
            System.out.println("\n=== LISTENING HISTORY ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                System.out.printf("Title: %s | Played At: %s%n",
                        rs.getString("title"),
                        rs.getTimestamp("played_at"));
            }
            if (!found) logger.warn("User [{}] has no history", user.getUserId());
        } catch (Exception e) {
            logger.error("Error fetching history for user [{}]", user.getUserId(), e);
        }
    }

    public void viewRecentlyPlayed(User user, int limit) {
        logger.info("User [{}] viewing {} recently played songs", user.getUserId(), limit);
        try (ResultSet rs = historyDAO.getRecentlyPlayed(user.getUserId(), limit)) {
            System.out.println("\n=== RECENTLY PLAYED ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                System.out.printf("Title: %s | Album: %s | Artist: %s | Played At: %s%n",
                        rs.getString("title"),
                        rs.getString("album_name"),
                        rs.getString("artist_name"),
                        rs.getTimestamp("played_at"));
            }
            if (!found) logger.warn("User [{}] has no recently played songs", user.getUserId());
        } catch (Exception e) {
            logger.error("Error fetching recently played songs for user [{}]", user.getUserId(), e);
        }
    }

    // ---------------- ARTIST OPERATIONS ----------------

    public void viewArtistSongsStats(int userId) {
        logger.info("Artist [{}] viewing own songs & stats", userId);
        try (ResultSet rs = songDAO.getSongsByArtistId(userId)) {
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
            if (!found) logger.warn("Artist [{}] has no songs uploaded", userId);
        } catch (Exception e) {
            logger.error("Error fetching artist [{}] songs stats", userId, e);
        }
    }

    public void uploadSong(int userId) {
        logger.info("Artist [{}] uploading a song", userId);
        System.out.println("\n=== Upload Song ===");

        List<Album> albums = new AlbumDAO().getAlbumsByArtist(userId);
        for (Album a : albums) {
            System.out.printf("ID: %d | Title: %s | Release: %s%n",
                    a.getAlbumId(), a.getTitle(), a.getReleaseDate());
        }

       int albumId;
        while (true) {
            System.out.print("Enter Album ID to add song to: ");
            try {
                albumId = Integer.parseInt(sc.nextLine());
                int finalAlbumId = albumId;
                boolean exists = albums.stream().anyMatch(a -> a.getAlbumId() == finalAlbumId);
                if (exists) break;
                System.out.println("Invalid Album ID.");
            } catch (Exception e) {
                System.out.println("Invalid input.");
            }
        }

        System.out.print("Enter Song Title: ");
        String title = sc.nextLine().trim();

        System.out.print("Genre: ");
        String genre = sc.nextLine().trim();

        System.out.print("Duration (seconds): ");
        int duration = Integer.parseInt(sc.nextLine());

        System.out.print("Release Date (yyyy-mm-dd): ");
        String releaseDate = sc.nextLine().trim();

        boolean success = songDAO.addSong(userId, albumId, title, genre, duration, releaseDate);
        System.out.println(success ? "Song uploaded successfully!" : "Failed to upload song.");
        logger.info("Artist [{}] uploaded song [{}] successfully: {}", userId, title, success);
    }

    public void updateSong(int userId) {
        try {
            System.out.print("Enter Song ID to update: ");
            int songId = Integer.parseInt(sc.nextLine());
            logger.info("Artist [{}] updating song ID [{}]", userId, songId);

            try (ResultSet rs = songDAO.getSongById(songId)) {
                if (rs == null || !rs.next()) {
                    System.out.println("Song not found!");
                    logger.warn("Song ID [{}] not found for update", songId);
                    return;
                }

                String currentTitle = rs.getString("title");
                System.out.print("New Title (Enter to keep current): ");
                String titleInput = sc.nextLine().trim();
                String title = titleInput.isEmpty() ? currentTitle : titleInput;

                String currentGenre = rs.getString("genre");
                System.out.print("New Genre (Enter to keep current): ");
                String genreInput = sc.nextLine().trim();
                String genre = genreInput.isEmpty() ? currentGenre : genreInput;

                int currentDuration = rs.getInt("duration");
                System.out.print("New Duration (Enter to keep current): ");
                String durInput = sc.nextLine().trim();
                int duration = durInput.isEmpty() ? currentDuration : Integer.parseInt(durInput);

                String currentDate = rs.getString("release_date");
                System.out.print("New Release Date (yyyy-mm-dd, Enter to keep current): ");
                String dateInput = sc.nextLine().trim();
                String releaseDate = dateInput.isEmpty() ? currentDate.substring(0, 10) : dateInput;

                boolean success = songDAO.updateSong(songId, title, genre, duration, releaseDate);
                System.out.println(success ? "Song updated successfully!" : "Failed to update song.");
                logger.info("Song [{}] update success: {}", songId, success);
            }

        } catch (Exception e) {
            logger.error("Error updating song", e);
        }
    }

    public void deleteSong(int userId) {
        try {
            System.out.print("Enter Song ID to delete: ");
            int songId = Integer.parseInt(sc.nextLine());
            boolean success = songDAO.deleteSong(songId);
            System.out.println(success ? "Song deleted successfully!" : "Failed to delete song.");
            logger.info("Artist [{}] deleted song [{}] success: {}", userId, songId, success);
        } catch (Exception e) {
            logger.error("Error deleting song", e);
        }
    }

    public void viewSongFavorites(int artistId) {
        logger.info("Artist [{}] viewing users who favorited their songs", artistId);
        try (ResultSet rs = songDAO.getSongFavorites(artistId)) {
            System.out.println("\n=== Users Who Favorited My Songs ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                System.out.printf("Song: %s | User: %s | Favorited At: %s%n",
                        rs.getString("title"),
                        rs.getString("username"),
                        rs.getTimestamp("added_at"));
            }
            if (!found) logger.warn("No users have favorited songs for artist [{}]", artistId);
        } catch (Exception e) {
            logger.error("Error viewing song favorites for artist [{}]", artistId, e);
        }
    }

    public void viewAlbums(int userId) {
        AlbumDAO albumDAO = new AlbumDAO();
        List<Album> albums = albumDAO.getAlbumsByArtist(userId);
        System.out.println("\n=== My Albums ===");
        if (albums.isEmpty()) {
            System.out.println("No albums found. Please create an album first!");
            logger.warn("Artist [{}] has no albums", userId);
            return;
        }

        for (Album album : albums) {
            System.out.printf("ID: %d | Title: %s | Release: %s%n",
                    album.getAlbumId(), album.getTitle(), album.getReleaseDate());
        }
        logger.info("Artist [{}] viewed albums successfully", userId);
    }
}

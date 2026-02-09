package com.revplay.service;

import com.revplay.dao.PlaylistDAO;
import com.revplay.model.Playlist;
import com.revplay.model.User;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class PlaylistService {

    private static final Logger logger = LogManager.getLogger(PlaylistService.class);

    private PlaylistDAO playlistDAO = new PlaylistDAO();
    private Scanner sc = new Scanner(System.in);

    public void playlistMenu(User user) {
        boolean exit = false;
        while (!exit) {
            System.out.println("\n=== PLAYLIST MENU ===");
            System.out.println("1. Create Playlist");
            System.out.println("2. View My Playlists");
            System.out.println("3. View Public Playlists");
            System.out.println("4. Add Song to Playlist");
            System.out.println("5. Remove Song from Playlist");
            System.out.println("6. View Songs in a Playlist");
            System.out.println("7. Back to Main Menu");
            System.out.println("8. Update Playlist");
            System.out.println("9. Delete Playlist");
            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> createPlaylist(user);
                case "2" -> viewMyPlaylists(user);
                case "3" -> viewAllPublicPlaylists(user);
                case "4" -> addSongToPlaylist();
                case "5" -> removeSongFromPlaylist();
                case "6" -> viewSongsInPlaylist(user);
                case "7" -> exit = true;
                case "8" -> updatePlaylistDetails(user);
                case "9" -> deletePlaylist(user);
                default -> {
                    System.out.println("Invalid choice! Please select 1-9.");
                    logger.warn("Invalid menu choice '{}' by userId={}", choice, user.getUserId());
                }
            }
        }
    }

    // ---------------- CREATE ----------------
    void createPlaylist(User user) {
        try {
            System.out.print("Playlist Name: ");
            String name = sc.nextLine();
            System.out.print("Description: ");
            String desc = sc.nextLine();
            System.out.print("Public? (Y/N): ");
            boolean isPublic = sc.nextLine().trim().equalsIgnoreCase("Y");
            String password = null;
            if (!isPublic) {
                System.out.print("Set password for private playlist: ");
                password = sc.nextLine();
            }

            Playlist playlist = isPublic ?
                    new Playlist(name, desc, true, user.getUserId()) :
                    new Playlist(name, desc, false, user.getUserId(), password);

            boolean success = playlistDAO.createPlaylist(playlist);
            if (success) {
                logger.info("Playlist '{}' created by userId={}", name, user.getUserId());
                System.out.println("Playlist created!");
            } else {
                logger.warn("Failed to create playlist '{}' by userId={}", name, user.getUserId());
                System.out.println("Failed to create playlist.");
            }
        } catch (Exception e) {
            logger.error("Error creating playlist for userId={}", user.getUserId(), e);
        }
    }

    // ---------------- VIEW ----------------
    private void viewMyPlaylists(User user) {
        try (ResultSet rs = playlistDAO.getUserPlaylists(user.getUserId())) {
            System.out.println("\n=== My Playlists ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                String pub = "Y".equals(rs.getString("is_public")) ? "Public" : "Private";
                System.out.printf("ID: %d | Name: %s | Description: %s | %s%n",
                        rs.getInt("playlist_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        pub);
            }
            if (!found) System.out.println("You have no playlists.");
            logger.info("Displayed playlists for userId={}", user.getUserId());
        } catch (Exception e) {
            logger.error("Error viewing playlists for userId={}", user.getUserId(), e);
        }
    }

    public void viewAllPublicPlaylists(User currentUser) {
        try (ResultSet rs = playlistDAO.getPublicPlaylists()) {
            System.out.println("\n=== Public Playlists ===");
            boolean found = false;
            while (rs != null && rs.next()) {
                found = true;
                int id = rs.getInt("playlist_id");
                String name = rs.getString("name");
                String desc = rs.getString("description");
                String owner = rs.getString("owner_name").equalsIgnoreCase(currentUser.getName()) ? "You" : rs.getString("owner_name");

                System.out.printf("ID: %d | Name: %s | Description: %s | Owner: %s | Public%n",
                        id, name, desc, owner);
            }
            if (!found) System.out.println("No public playlists available.");
            logger.info("Displayed public playlists for userId={}", currentUser.getUserId());
        } catch (SQLException e) {
            logger.error("Error fetching public playlists for userId={}", currentUser.getUserId(), e);
        }
    }

    // ---------------- ADD SONG ----------------
    private void addSongToPlaylist() {
        try {
            System.out.print("Playlist ID: ");
            int playlistId = Integer.parseInt(sc.nextLine());

            if (!playlistDAO.playlistExists(playlistId)) {
                System.out.println("Playlist ID does not exist.");
                logger.warn("Attempted to add song to non-existent playlistId={}", playlistId);
                return;
            }

            System.out.print("Song ID to add: ");
            int songId = Integer.parseInt(sc.nextLine());

            if (!playlistDAO.songExists(songId)) {
                System.out.println("Song ID does not exist.");
                logger.warn("Attempted to add non-existent songId={} to playlistId={}", songId, playlistId);
                return;
            }

            boolean success = playlistDAO.addSongToPlaylistIfNotExists(playlistId, songId);
            if (success) {
                System.out.println("Song added!");
                logger.info("Song ID={} added to playlistId={}", songId, playlistId);
            } else {
                System.out.println("Failed to add song.");
                logger.warn("Failed to add song ID={} to playlistId={}", songId, playlistId);
            }
        } catch (Exception e) {
            logger.error("Error adding song to playlist", e);
        }
    }

    // ---------------- REMOVE SONG ----------------
    private void removeSongFromPlaylist() {
        try {
            System.out.print("Playlist ID: ");
            int playlistId = Integer.parseInt(sc.nextLine());

            System.out.print("Song ID to remove: ");
            int songId = Integer.parseInt(sc.nextLine());

            boolean success = playlistDAO.removeSongFromPlaylist(playlistId, songId);
            if (success) {
                System.out.println("Song removed!");
                logger.info("Song ID={} removed from playlistId={}", songId, playlistId);
            } else {
                System.out.println("Failed to remove song.");
                logger.warn("Failed to remove song ID={} from playlistId={}", songId, playlistId);
            }
        } catch (Exception e) {
            logger.error("Error removing song from playlist", e);
        }
    }

    // ---------------- VIEW SONGS ----------------
    private void viewSongsInPlaylist(User user) {
        try {
            System.out.print("Playlist ID: ");
            int playlistId = Integer.parseInt(sc.nextLine());

            // Private playlist check
            try (ResultSet infoRs = playlistDAO.getPlaylistInfo(playlistId)) {
                if (infoRs != null && infoRs.next()) {
                    boolean isPublic = "Y".equals(infoRs.getString("is_public"));
                    String password = infoRs.getString("playlist_password");
                    int ownerId = infoRs.getInt("user_id");

                    if (!isPublic && user.getUserId() != ownerId) {
                        System.out.print("This is private. Enter password: ");
                        if (!sc.nextLine().equals(password)) {
                            System.out.println("Incorrect password! Cannot access playlist.");
                            logger.warn("Incorrect password attempt for playlistId={} by userId={}", playlistId, user.getUserId());
                            return;
                        }
                    }
                }
            }

            try (ResultSet rs = playlistDAO.getSongsInPlaylist(playlistId)) {
                System.out.println("\n=== Songs in Playlist ===");
                boolean found = false;
                while (rs != null && rs.next()) {
                    found = true;
                    System.out.printf("ID: %d | Title: %s | Genre: %s | Album: %s | Artist: %s%n",
                            rs.getInt("song_id"),
                            rs.getString("title"),
                            rs.getString("genre"),
                            rs.getString("album_name"),
                            rs.getString("artist_name"));
                }
                if (!found) System.out.println("No songs in this playlist.");
                logger.info("Displayed songs in playlistId={} for userId={}", playlistId, user.getUserId());
            }

        } catch (Exception e) {
            logger.error("Error viewing songs in playlist for userId={}", user.getUserId(), e);
        }
    }

    // ---------------- UPDATE ----------------
    private void updatePlaylistDetails(User user) {
        try {
            System.out.print("Enter Playlist ID to update: ");
            int playlistId = Integer.parseInt(sc.nextLine());

            System.out.print("New Playlist Name: ");
            String name = sc.nextLine();

            System.out.print("New Description: ");
            String description = sc.nextLine();

            System.out.print("Public? (Y/N): ");
            boolean isPublic = sc.nextLine().equalsIgnoreCase("Y");

            String password = null;
            if (!isPublic) {
                System.out.print("Set password for private playlist: ");
                password = sc.nextLine();
            }

            boolean ok = playlistDAO.updatePlaylist(playlistId, name, description, isPublic, password);
            if (ok) {
                System.out.println("Playlist updated!");
                logger.info("Playlist ID={} updated by userId={}", playlistId, user.getUserId());
            } else {
                System.out.println("Failed to update playlist.");
                logger.warn("Failed to update playlist ID={} by userId={}", playlistId, user.getUserId());
            }

        } catch (Exception e) {
            logger.error("Error updating playlist for userId={}", user.getUserId(), e);
        }
    }

    // ---------------- DELETE ----------------
    public void deletePlaylist(User user) {
        try {
            System.out.print("Enter Playlist ID to delete: ");
            int playlistId = Integer.parseInt(sc.nextLine());

            if (playlistDAO.hasSongsInPlaylist(playlistId)) {
                playlistDAO.removeAllSongsFromPlaylist(playlistId);
                logger.info("All songs removed from playlistId={}", playlistId);
            }

            boolean deleted = playlistDAO.deletePlaylist(playlistId, user.getUserId());
            if (deleted) {
                System.out.println("Playlist deleted!");
                logger.info("Playlist ID={} deleted by userId={}", playlistId, user.getUserId());
            } else {
                System.out.println("Failed to delete playlist. Make sure it's your playlist.");
                logger.warn("Failed to delete playlist ID={} by userId={}", playlistId, user.getUserId());
            }

        } catch (Exception e) {
            logger.error("Error deleting playlist for userId={}", user.getUserId(), e);
            System.out.println("Error deleting playlist!");
        }
    }
}

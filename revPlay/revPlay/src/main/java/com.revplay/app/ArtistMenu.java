package com.revplay.app;

import com.revplay.model.User;
import com.revplay.service.ArtistService;
import com.revplay.service.SongService;

import java.util.Scanner;

public class ArtistMenu {

    private static Scanner sc = new Scanner(System.in);
    private static ArtistService artistService = new ArtistService();
    private static SongService songService = new SongService();

    public static void showMenu(User user) {
        boolean exit = false;

        while (!exit) {
            System.out.println("\n=== ARTIST MENU ===");
            System.out.println("1. View Artist Profile");
            System.out.println("2. Update Artist Profile");
            System.out.println("3. Create Album");
            System.out.println("4. Add Songs to Album");
            System.out.println("5. Upload Song");
            System.out.println("6. View My Albums");
            System.out.println("7. View My Songs & Stats");
            System.out.println("8. Update Song Details");
            System.out.println("9. Update Album Details");
            System.out.println("10. Delete Song");
            System.out.println("11. Delete Album");
            System.out.println("12. View Users Who Favorited My Songs");
            System.out.println("13. Change Password");
            System.out.println("14. Logout");

            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> artistService.showArtistProfile(user.getUserId()); // View profile
                case "2" -> artistService.updateArtistProfile(user.getUserId()); // Update profile
                case "3" -> artistService.createAlbum(user.getUserId()); // Create album
                case "4" -> artistService.addSongsToAlbum(user.getUserId()); // Add songs to album
                case "5" -> songService.uploadSong(user.getUserId()); // Upload song
                case "6" -> artistService.viewAlbums(user.getUserId()); // View my albums
                case "7" -> songService.viewArtistSongsStats(user.getUserId()); // View songs & stats
                case "8" -> songService.updateSong(user.getUserId()); // Update song info
                case "9" -> artistService.updateAlbum(user.getUserId()); // Update album info
                case "10" -> songService.deleteSong(user.getUserId()); // Delete song
                case "11" -> artistService.deleteAlbum(user.getUserId()); // Delete album
                case "12" -> songService.viewSongFavorites(user.getUserId()); // Users who favorited
                case "13" -> artistService.changePassword(user.getUserId());
                case "14" -> exit = true;
                default -> System.out.println("Invalid choice! Please choose 1-14.");
            }

        }
    }
}

package com.revplay.app;

import com.revplay.model.User;
import com.revplay.service.PlaylistService;
import com.revplay.service.SearchService;
import com.revplay.service.SongService;
import com.revplay.service.UserService;

import java.util.Scanner;

public class UserMenu {

    private static Scanner sc = new Scanner(System.in);
    private static SongService songService = new SongService();
    private static PlaylistService playlistService = new PlaylistService();
    private static UserService userService = new UserService();
    private static SearchService searchService = new SearchService();

    public static void showMenu(User user) {
        boolean exit = false;

        while (!exit) {
            System.out.println("\n=== USER MENU ===");
            System.out.println("1. View Profile");
            System.out.println("2. Search song by keyword");
            System.out.println("3. View Listening History");
            System.out.println("4. Manage Favorites");
            System.out.println("5. Manage Playlists");
            System.out.println("6. View Recently Played");
            System.out.println("7. Browse content by categories");
            System.out.println("8. Play a Song");
            System.out.println("9. Change Password");

            System.out.println("10. Logout");

            System.out.print("Choose: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1" -> System.out.println(user); // Profile will show nicely now
                case "2" -> {
                    System.out.print("Enter keyword to search songs/artists/albums :  ");
                    String keyword = sc.nextLine();
                    searchService.searchAndDisplay(keyword); // Calls the method you just added
                }
                case "3" -> songService.viewHistory(user);
                case "4" -> songService.favoriteMenu(user);
                case "5" -> playlistService.playlistMenu(user);
                case "6" -> songService.viewRecentlyPlayed(user, 5); // show last 5 songs
                case "7" -> searchService.browseByCategory();
                case "8" ->songService.songMenu(user);
                case "9" -> userService.changePassword(user);
                case "10" -> exit = true;
                default -> System.out.println("Invalid choice! Please select 1-10.");
            }
        }
    }
}

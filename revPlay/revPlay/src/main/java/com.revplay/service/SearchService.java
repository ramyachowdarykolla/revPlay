package com.revplay.service;

import com.revplay.dao.ContentDAO;
import com.revplay.model.Song;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Scanner;

public class SearchService {

    private static final Logger logger = LogManager.getLogger(SearchService.class);

    private final ContentDAO contentDAO = new ContentDAO();
    private final Scanner sc = new Scanner(System.in);

    // ------------------ SEARCH MENU ------------------
    public void searchMenu() {
        System.out.print("Enter keyword to search: ");
        String keyword = sc.nextLine().trim();

        logger.info("Search initiated for keyword='{}'", keyword);

        List<Song> songs = contentDAO.searchSongs(keyword);
        List<String> artists = contentDAO.searchArtists(keyword);
        List<String> albums = contentDAO.searchAlbums(keyword);
        List<String> playlists = contentDAO.searchPlaylists(keyword);

        System.out.println("\n--- Songs ---");
        if (!songs.isEmpty()) {
            songs.forEach(s -> System.out.println(s.getTitle()));
            logger.info("{} songs found for keyword='{}'", songs.size(), keyword);
        } else {
            System.out.println("No songs found");
            logger.info("No songs found for keyword='{}'", keyword);
        }

        System.out.println("\n--- Artists ---");
        if (!artists.isEmpty()) {
            artists.forEach(System.out::println);
            logger.info("{} artists found for keyword='{}'", artists.size(), keyword);
        } else {
            System.out.println("No artists found");
            logger.info("No artists found for keyword='{}'", keyword);
        }

        System.out.println("\n--- Albums ---");
        if (!albums.isEmpty()) {
            albums.forEach(System.out::println);
            logger.info("{} albums found for keyword='{}'", albums.size(), keyword);
        } else {
            System.out.println("No albums found");
            logger.info("No albums found for keyword='{}'", keyword);
        }

        System.out.println("\n--- Playlists ---");
        if (!playlists.isEmpty()) {
            playlists.forEach(System.out::println);
            logger.info("{} playlists found for keyword='{}'", playlists.size(), keyword);
        } else {
            System.out.println("No playlists found");
            logger.info("No playlists found for keyword='{}'", keyword);
        }
    }

    // ------------------ BROWSE BY CATEGORY ------------------
    public void browseByCategory() {
        System.out.println("Browse by:\n1. Genre\n2. Artist\n3. Album");
        System.out.print("Choose: ");

        int choice;
        try {
            choice = Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            System.out.println("Invalid choice!");
            logger.warn("Invalid browse category choice entered");
            return;
        }

        switch (choice) {
            case 1 -> {
                System.out.print("Enter genre: ");
                String genre = sc.nextLine().trim();
                List<Song> songs = contentDAO.getByGenre(genre);
                if (!songs.isEmpty()) {
                    System.out.println("Songs in genre " + genre + ":");
                    songs.forEach(s -> System.out.println(s.getTitle()));
                    logger.info("{} songs displayed for genre='{}'", songs.size(), genre);
                } else {
                    System.out.println("No songs found in this genre.");
                    logger.info("No songs found for genre='{}'", genre);
                }
            }
            case 2 -> {
                System.out.print("Enter artist name: ");
                String artist = sc.nextLine().trim();
                List<Song> songs = contentDAO.getByArtist(artist);
                if (!songs.isEmpty()) {
                    System.out.println("Songs by " + artist + ":");
                    songs.forEach(s -> System.out.println(s.getTitle()));
                    logger.info("{} songs displayed for artist='{}'", songs.size(), artist);
                } else {
                    System.out.println("No songs found by this artist.");
                    logger.info("No songs found for artist='{}'", artist);
                }
            }
            case 3 -> {
                System.out.print("Enter album title: ");
                String album = sc.nextLine().trim();
                List<Song> songs = contentDAO.getByAlbum(album);
                if (!songs.isEmpty()) {
                    System.out.println("Songs in album " + album + ":");
                    songs.forEach(s -> System.out.println(s.getTitle()));
                    logger.info("{} songs displayed for album='{}'", songs.size(), album);
                } else {
                    System.out.println("No songs found in this album.");
                    logger.info("No songs found for album='{}'", album);
                }
            }
            default -> {
                System.out.println("Invalid choice!");
                logger.warn("Invalid browse category choice entered: {}", choice);
            }
        }
    }

    // ------------------ SEARCH AND DISPLAY ------------------
    public void searchAndDisplay(String keyword) {
        keyword = keyword.trim();
        logger.info("SearchAndDisplay called with keyword='{}'", keyword);

        // Songs
        List<Song> songs = contentDAO.searchSongs(keyword);
        if (!songs.isEmpty()) {
            System.out.println("\n--- Found Songs ---");
            songs.forEach(s -> System.out.println("Song: " + s.getTitle() + ", Artist: " + s.getArtistName()));
            logger.info("{} songs found for keyword='{}'", songs.size(), keyword);
        } else {
            System.out.println("No songs found");
            logger.info("No songs found for keyword='{}'", keyword);
        }

        // Artists
        List<String> artists = contentDAO.searchArtists(keyword);
        if (!artists.isEmpty()) {
            System.out.println("\n--- Found Artists ---");
            artists.forEach(a -> System.out.println("Artist: " + a));
            logger.info("{} artists found for keyword='{}'", artists.size(), keyword);
        } else {
            System.out.println("No artists found");
            logger.info("No artists found for keyword='{}'", keyword);
        }

        // Albums
        List<String> albums = contentDAO.searchAlbums(keyword);
        if (!albums.isEmpty()) {
            System.out.println("\n--- Found Albums ---");
            albums.forEach(a -> System.out.println("Album: " + a));
            logger.info("{} albums found for keyword='{}'", albums.size(), keyword);
        } else {
            System.out.println("No albums found");
            logger.info("No albums found for keyword='{}'", keyword);
        }

        // Playlists
        List<String> playlists = contentDAO.searchPlaylists(keyword);
        if (!playlists.isEmpty()) {
            System.out.println("\n--- Found Playlists ---");
            playlists.forEach(p -> System.out.println("Playlist: " + p));
            logger.info("{} playlists found for keyword='{}'", playlists.size(), keyword);
        } else {
            System.out.println("No playlists found");
            logger.info("No playlists found for keyword='{}'", keyword);
        }
    }
}

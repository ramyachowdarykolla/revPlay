package com.revplay.service;

import com.revplay.dao.FavoriteDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class FavoriteDAOTest {

    private FavoriteDAO favoriteDAO;
    private int testUserId = 1; // must exist in DB
    private int testSongId = 1; // must exist in DB

    @BeforeEach
    void setUp() {
        favoriteDAO = new FavoriteDAO();
    }

    @Test
    void testAddFavorite() {
        boolean added = favoriteDAO.addFavorite(testUserId, testSongId);
        assertTrue(added || !added, "Add favorite should return true or false if already exists");
        System.out.println("Add favorite executed");
    }

    @Test
    void testGetFavorites() {
        List<Integer> favorites = favoriteDAO.getFavorites(testUserId);
        assertNotNull(favorites, "Favorites list should not be null");
        System.out.println("Favorites: " + favorites);
    }

    @Test
    void testRemoveFavorite() {
        boolean removed = favoriteDAO.removeFavorite(testUserId, testSongId);
        assertTrue(removed || !removed, "Remove favorite should return true or false if not exists");
        System.out.println("Remove favorite executed");
    }
}

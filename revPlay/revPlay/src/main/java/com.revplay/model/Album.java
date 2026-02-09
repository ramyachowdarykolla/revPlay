package com.revplay.model;

import java.time.LocalDate;

public class Album {

    private int albumId;
    private String title;
    private LocalDate releaseDate;

    public Album(int albumId, String title, LocalDate releaseDate) {
        this.albumId = albumId;
        this.title = title;
        this.releaseDate = releaseDate;
    }

    public int getAlbumId() {
        return albumId;
    }

    public String getTitle() {
        return title;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    @Override
    public String toString() {
        return "Album ID: " + albumId +
               "\nTitle: " + title +
               "\nRelease Date: " + releaseDate +
               "\n--------------------";
    }
}

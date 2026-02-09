package com.revplay.model;

public class Song {
    private int songId;
    private String title;
    private String genre;
    private String albumName;
    private String artistName;

    public Song(int songId, String title, String genre, String albumName, String artistName) {
        this.songId = songId;
        this.title = title;
        this.genre = genre;
        this.albumName = albumName;
        this.artistName = artistName;
    }

    public int getSongId() { return songId; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getAlbumName() { return albumName; }
    public String getArtistName() { return artistName; }

    @Override
    public String toString() {
        return "Song ID: " + songId + "\nTitle: " + title + "\nGenre: " + genre +
                "\nAlbum: " + albumName + "\nArtist: " + artistName + "\n--------------------";
    }
}

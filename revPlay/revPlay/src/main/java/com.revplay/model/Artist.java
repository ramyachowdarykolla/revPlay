package com.revplay.model;

public class Artist {
    private int artistId;
    private int userId;
    private String bio;
    private String genre;
    private String socialLinks;

    public Artist(int userId, String bio, String genre, String socialLinks) {
        this.userId = userId;
        this.bio = bio;
        this.genre = genre;
        this.socialLinks = socialLinks;
    }

    public Artist(int artistId, int userId, String bio, String genre, String socialLinks) {
        this.artistId = artistId;
        this.userId = userId;
        this.bio = bio;
        this.genre = genre;
        this.socialLinks = socialLinks;
    }

    public int getArtistId() { return artistId; }
    public int getUserId() { return userId; }
    public String getBio() { return bio; }
    public String getGenre() { return genre; }
    public String getSocialLinks() { return socialLinks; }

    public void setBio(String bio) { this.bio = bio; }
    public void setGenre(String genre) { this.genre = genre; }
    public void setSocialLinks(String socialLinks) { this.socialLinks = socialLinks; }
}

package com.revplay.model;

public class Playlist {
    private int playlistId;
    private String name;
    private String description;
    private boolean isPublic;
    private int userId;
    private String password; // Only for private playlists

    // Constructor for public playlist
    public Playlist(String name, String description, boolean isPublic, int userId) {
        this.name = name;
        this.description = description;
        this.isPublic = isPublic;
        this.userId = userId;
        this.password = null;
    }

    // Constructor for private playlist with password
    public Playlist(String name, String description, boolean isPublic, int userId, String password) {
        this.name = name;
        this.description = description;
        this.isPublic = isPublic;
        this.userId = userId;
        this.password = password;
    }

    public int getPlaylistId() { return playlistId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isPublic() { return isPublic; }
    public int getUserId() { return userId; }
    public String getPassword() { return password; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return "Playlist ID: " + playlistId +
                "\nName: " + name +
                "\nDescription: " + description +
                "\nPublic: " + (isPublic ? "Yes" : "No") +
                "\n---------------------------";
    }
}

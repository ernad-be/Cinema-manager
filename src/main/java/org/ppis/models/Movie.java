package org.ppis.models;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Movie {
    private int id;
    private String title;
    private int duration; // in minutes
    private int releaseYear;
    private int genreId;
    private int distributorId;
    private int directorId;

    private String posterFileName = "no-poster-available.png"; // Default poster

    private List<Integer> actorIDs = new ArrayList<>();

    public Movie() {
    }

    public Movie(int id, String title, int duration, int releaseYear, int genreId, int distributorId, int directorId) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.releaseYear = releaseYear;
        this.genreId = genreId;
        this.distributorId = distributorId;
        this.directorId = directorId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public int getReleaseYear() {
        return releaseYear;
    }

    public void setReleaseYear(int releaseYear) {
        this.releaseYear = releaseYear;
    }

    public int getGenreId() {
        return genreId;
    }

    public void setGenreId(int genreId) {
        this.genreId = genreId;
    }

    public int getDistributorId() {
        return distributorId;
    }
    
    public void setDistributorId(int distributorId) {
        this.distributorId = distributorId;
    }

    public int getDirectorId() {
        return directorId;
    }

    public void setDirectorId(int directorId) {
        this.directorId = directorId;
    }

    public String getPosterFileName() {
        return posterFileName;
    }

    public void setPosterFileName(String posterFileName) {
        this.posterFileName = posterFileName;
    }

    public File getPosterFile(String posterFolderPath) {
        File posterFile = new File(posterFolderPath, posterFileName);
        if (posterFile.exists()) {
            return posterFile;
        } else {
            return new File(posterFolderPath, "no-poster-available.png");
        }
    }

    public void setActors(List<Integer> actorIDs) { this.actorIDs = actorIDs; }
    public List<Integer> getActors() { return actorIDs; }

}

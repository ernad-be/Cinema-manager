package org.ppis.models;

public class MovieCBoxItem {
    private int id;
    private String title;

    public MovieCBoxItem(int id, String title) {
        this.id = id;
        this.title = title;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }

    @Override
    public String toString() {
        return title; // This is what ComboBox displays
    }

}

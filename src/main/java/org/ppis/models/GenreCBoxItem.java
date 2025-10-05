package org.ppis.models;

public class GenreCBoxItem {
    private int id;
    private String name;

    public GenreCBoxItem(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return name; // This is what ComboBox displays
    }
}

package org.ppis.models;

public class DistributorCBoxItem {
    private int id;
    private String name;

    public DistributorCBoxItem(int id, String name) {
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

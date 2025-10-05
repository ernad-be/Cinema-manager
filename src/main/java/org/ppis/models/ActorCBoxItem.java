package org.ppis.models;

public class ActorCBoxItem {
    private int id;
    private String name;
    private String surname;

    public ActorCBoxItem(int id, String name, String surname) {
        this.id = id;
        this.name = name;
        this.surname = surname;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getSurname() { return surname; }

    @Override
    public String toString() {
        return name + " " + surname; // This is what ComboBox displays
    }
}

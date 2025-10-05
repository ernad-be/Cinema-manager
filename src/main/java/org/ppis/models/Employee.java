package org.ppis.models;

public class Employee {
    private int id;
    private String name;
    private String surname;
    private String position;

    public Employee() {
    }

    public Employee(int id, String name, String surname, String position) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.position = position;
    }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public void setName(String name) { this.name = name; }
    public String getName() { return name; }

    public void setSurname(String surname) { this.surname = surname; }
    public String getSurname() { return surname; }

    public void setPosition(String position) { this.position = position; }
    public String getPosition() { return position; }
        
}

package org.ppis.models;

public class Customer {
    private int id;
    private String name;
    private String surname;
    private String phoneNumber;

    public Customer() {
    }

    public Customer(int id, String name, String surname, String phoneNum) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.phoneNumber = phoneNum;
    }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public void setName(String name) { this.name = name; }
    public String getName() { return name; }

    public void setSurname(String surname) { this.surname = surname; }
    public String getSurname() { return surname; }

    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getPhoneNumber() { return phoneNumber; }
        
}

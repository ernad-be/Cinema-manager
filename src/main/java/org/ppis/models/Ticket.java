package org.ppis.models;

public class Ticket {
    private int seatNum;
    private int screeningID;
    private float  price;
    private int empoyeeID;
    private Integer reservationID = null; // set to Integer insetad of int so it can be null

    public Ticket() {
    }

    public Ticket(int seatNum, int screeningID, float  price, int empoyeeID, int reservationID) {
        this.seatNum = seatNum;
        this.screeningID = screeningID;
        this.price = price;
        this.empoyeeID = empoyeeID;
        this.reservationID = reservationID;
    }

    public void setSeatNum(int seatNum) { this.seatNum = seatNum; }
    public int getSeatNum() { return seatNum; }

    public void setScreeningID(int screeningID) { this.screeningID = screeningID; }
    public int getScreeningID() { return screeningID; }

    public void setPrice(float price) { this.price = price; }
    public float getPrice() { return price; }

    public void setEmployeeId(int empoyeeID) { this.empoyeeID = empoyeeID; }
    public int getEmployeeId() { return empoyeeID; }

    public void setReservationId(Integer reservationID) { this.reservationID = reservationID; }
    public Integer getReservationId() { return  reservationID; }

}

package org.ppis.models;

public class ReservationView {
    private Reservation reservation;
    private Customer customer;

    public String dateTime;
    public String customerName;
    public String status;

    public ReservationView(Reservation r, Customer c) {
        this.reservation = r;
        this.customer = c;

        this.dateTime = r.getDateTime();
        this.customerName = c.getName() + " " + c.getSurname();
        this.status = r.getStatus();
    }

    public Customer getCustomer() {
        return customer;
    }

    public Reservation getReservation() {
        return reservation;
    }

    public String getCustomerName() { return customerName; }
    public String getDateTime() { return dateTime; }
    public String getStatus() { return status; }

}

package org.ppis.models;

public class TicketView {
    private String dateTime;
    private String movieTitle;
    private String hallName;
    private String price;

    private Ticket ticket;

    public TicketView(Ticket t, Screening s, Movie m, Hall h) {
        this.dateTime = s.date_time;
        this.movieTitle = m.getTitle();
        this.hallName = h.getName();
        this.price = String.format("%.2f$", t.getPrice());

        this.ticket = t;
    }

    public String getDateTime() { return dateTime; }
    public String getMovieTitle() { return movieTitle; }
    public String getHallName() { return hallName; }
    public String getPrice() { return price; }
    public Ticket getTicket() { return ticket; }

}

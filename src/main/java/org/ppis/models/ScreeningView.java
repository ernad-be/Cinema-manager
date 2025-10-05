package org.ppis.models;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.ppis.dao.TicketDAO;
import org.ppis.models.*;

public class ScreeningView {
    private String date;
    private String time;
    private String movie;
    private String hall;
    private Integer hallCapacity = 1;
    private Integer availableSeats = 0;
    private String status;
    private Screening screening;

    private TicketDAO ticketDAO;


    public ScreeningView(Screening screening, Movie movie, Hall hall) {
        ticketDAO = new TicketDAO();

        this.movie = movie.getTitle();
        this.hall = hall.getName();
        this.hallCapacity = hall.getCapacity();
        this.date = screening.getDate_time().toLocalDate().toString();
        this.time = screening.getDate_time().toLocalTime().toString();
        Integer soldTicketes = ticketDAO.getTicketsForScreening(screening.getId()).size();
        this.availableSeats = hallCapacity - soldTicketes;
        this.screening = screening;

        // Determine status based on current date and time
        Integer movie_duration  = movie.getDuration(); // in minutes

        if (
            screening.getDate_time().isBefore(LocalDateTime.now()) &&
            screening.getDate_time().plusMinutes(movie_duration).isAfter(LocalDateTime.now())) {
            this.status = "Ongoing";
        } else if (screening.getDate_time().isAfter(LocalDateTime.now())) {
            this.status = "Upcoming";
        } else {
            this.status = "Completed";
        } 

    }

    public ScreeningView(String date, String time, String movie, String hall, Integer availableSeats, String status) {
        this.date = date;
        this.time = time;
        this.movie = movie;
        this.hall = hall;
        this.availableSeats = availableSeats;
        this.status = status;
    }

    public String getDate() { return date; }
    public String getTime() { return time; }
    public String getMovie() { return movie; }
    public String getHall() { return hall; }
    public Integer getAvailableSeats() { return availableSeats; }
    public String getAvailableSeatsStr() {return String.valueOf(availableSeats); }
    public String getStatus() { return status; }
    public Screening getScreening() { return screening; }
    public Integer getHallCapacity() { return hallCapacity; }
}

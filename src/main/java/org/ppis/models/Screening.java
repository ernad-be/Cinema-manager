package org.ppis.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


public class Screening {
    public int id;
    public String date_time;
    public int hall_id;
    public int movie_id;

    public Screening() {
    }   

    public Screening(int id, String date_time, int hall_id, int movie_id) {
        this.id = id;
        this.date_time = date_time;
        this.hall_id = hall_id;
        this.movie_id = movie_id;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getDate_time() {
        // Define the pattern of your date string
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // Parse into LocalDateTime
        LocalDateTime dateTime = LocalDateTime.parse(this.date_time, formatter);

        return dateTime;
    }

    public void setDate_time(String date_time) {
        this.date_time = date_time;
    }

    public int getHall_id() {
        return hall_id;
    }

    public void setHall_id(int hall_id) {
        this.hall_id = hall_id;
    }

    public int getMovie_id() {
        return movie_id;
    }

    public void setMovie_id(int movie_id) {
        this.movie_id = movie_id;
    }

}

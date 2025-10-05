package org.ppis.models;

public class Reservation {
    private int id;
    private String date_time;
    private String status;
    private Integer empoyeeId;
    private int customerId;

    public Reservation(){
    }

    public Reservation(int id, String date_time, String status, Integer empoyeeId, int customerId) {
        this.id = id;
        this.date_time = date_time;
        this.status = status;
        this.empoyeeId = empoyeeId;
        this.customerId = customerId;
    }

    public void setId(int id) { this.id = id; }
    public int getId() { return id; }

    public void setDateTime(String date_time) { this.date_time = date_time; }
    public String getDateTime() { return date_time; }

    public void setStatus(String status) { this.status = status; }
    public String getStatus() { return status; }

    public void setEmployeeId(Integer empoyeeId) { this.empoyeeId = empoyeeId; }
    public Integer getEmpolyeeId() { return empoyeeId; }

    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public int getCustomerId() { return customerId; }

}

package model;


import java.time.LocalDate;

public class Task {

    private int id;
    private String title;
    private String status;
    private String addedBy;
    private LocalDate date;
    
    public Task(int id, String title, String status, String addedBy, LocalDate date) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.addedBy = addedBy;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }

    public String getAddedBy() {
        return addedBy;
    }

    public LocalDate getDate() {
        return date;
    }

    @Override
    public String toString() {
        return id + " | " + title + " | " + status + " | " + addedBy + " | " + date;
    }
}

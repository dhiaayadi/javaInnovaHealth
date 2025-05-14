package entities;

import java.time.LocalDateTime;
import java.util.Date;

public class Notification {
    private int id;
    private String message;
    private Date date;
    private boolean is_read;

    // Constructeurs


    public Notification(int id, String message, Date date, boolean is_read) {
        this.id = id;
        this.message = message;
        this.date = date;
        this.is_read = is_read;
    }

    public Notification(String message, Date date, boolean is_read) {
        this.message = message;
        this.date = date;
        this.is_read = is_read;
    }

    // Getters et Setters


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public boolean isIs_read() {
        return is_read;
    }

    public void setIs_read(boolean is_read) {
        this.is_read = is_read;
    }

    @Override
    public String toString() {
        return message; // Pour afficher directement le message
    }
}

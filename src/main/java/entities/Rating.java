package entities;

public class Rating {
    private int id;
    private int serviceId;
    private int note;

    public Rating() {}

    public Rating(int id, int serviceId, int note) {
        this.id = id;
        this.serviceId = serviceId;
        this.note = note;
    }

    public Rating(int serviceId, int note) {
        this.serviceId = serviceId;
        this.note = note;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getServiceId() { return serviceId; }
    public void setServiceId(int serviceId) { this.serviceId = serviceId; }

    public int getNote() { return note; }
    public void setNote(int note) { this.note = note; }
}

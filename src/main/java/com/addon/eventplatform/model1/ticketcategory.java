package com.addon.eventplatform.model1;

import jakarta.persistence.*;

@Entity
public class ticketcategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "event_id", nullable = false)
    private event event;

    private String name;
    private int capacity;
    private int bookedCount = 0;
    private String regStartDate;
    private String regEndDate;

    public ticketcategory() {}

    public ticketcategory(Long id, event event, String name, int capacity, int bookedCount, String regStartDate, String regEndDate) {
        this.id = id;
        this.event = event;
        this.name = name;
        this.capacity = capacity;
        this.bookedCount = bookedCount;
        this.regStartDate = regStartDate;
        this.regEndDate = regEndDate;
    }

    public int getRemainingSeats() {
        return Math.max(0, capacity - bookedCount);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public event getEvent() { return event; }
    public void setEvent(event event) { this.event = event; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getBookedCount() { return bookedCount; }
    public void setBookedCount(int bookedCount) { this.bookedCount = bookedCount; }
    public String getRegStartDate() { return regStartDate; }
    public void setRegStartDate(String regStartDate) { this.regStartDate = regStartDate; }
    public String getRegEndDate() { return regEndDate; }
    public void setRegEndDate(String regEndDate) { this.regEndDate = regEndDate; }
}

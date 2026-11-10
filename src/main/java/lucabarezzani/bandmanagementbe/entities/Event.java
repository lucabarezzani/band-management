package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table (name = "events")
@Inheritance(strategy = InheritanceType.JOINED) // joined perché così differenzio gli attributi per ogni tipologia di evento
public abstract class Event {
    @Id 
    @GeneratedValue 
    @Column (name = "event_id")
    private UUID id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, name = "starts_at")
    private Instant startsAt;

    @Column(nullable = false, name = "meeting_time")
    private Instant meetingTime;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private Double latitude;

    @Column(nullable = false)
    private Double longitude;

    @Column(nullable = false)
    private Boolean outdoor;

    @Column(length = 400)
    private String notes;

    @ManyToOne (fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "created_by")
    private User createdBy;

    @Column(nullable = false, name = "created_at")
    @CreationTimestamp 
    private Instant createdAt;

    @Column(nullable = false, name = "updated_at")
    @UpdateTimestamp 
    private Instant updated_at;

    public Event(){}

    public Event(String title, Instant startsAt, Instant meetingTime, String location, Double latitude,
            Double longitude, Boolean outdoor, String notes, User createdBy) {
        this.title = title;
        this.startsAt = startsAt;
        this.meetingTime = meetingTime;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.outdoor = outdoor;
        this.notes = notes;
        this.createdBy = createdBy;
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Instant getMeetingTime() {
        return meetingTime;
    }

    public void setMeetingTime(Instant meetingTime) {
        this.meetingTime = meetingTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public Boolean getOutdoor() {
        return outdoor;
    }

    public void setOutdoor(Boolean outdoor) {
        this.outdoor = outdoor;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdated_at() {
        return updated_at;
    }

    public void setUpdated_at(Instant updated_at) {
        this.updated_at = updated_at;
    }

    @Override
    public String toString() {
        return "id=" + id + ", title=" + title + ", startsAt=" + startsAt
                + ", meetingTime=" + meetingTime + ", location=" + location
                + ", outdoor=" + outdoor;
    }
}

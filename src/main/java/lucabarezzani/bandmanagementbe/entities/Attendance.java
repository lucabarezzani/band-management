package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.AttendanceId;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;

@Entity 
@Table (name = "attendances")
public class Attendance {

    @EmbeddedId 
    private AttendanceId id = new AttendanceId();

    @MapsId("userId")
    @ManyToOne 
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "user_id")
    private User user;

    @MapsId("eventId")
    @ManyToOne 
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "event_id")
    private Event event;

    @Column
    @Enumerated (EnumType.STRING)
    private ResponseEnum response;

    @Column(length = 400)
    private String reason;

    @Column(name = "created_at")
    @CreationTimestamp 
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp  
    private Instant updatedAt;

    public Attendance() {}

    public Attendance(User user, Event event, ResponseEnum response, String reason,
            Instant createdAt, Instant updatedAt) {
        this.id = new AttendanceId(user.getId(), event.getId());
        this.user = user;
        this.event = event;
        this.response = response;
        this.reason = reason;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Attendance(User user, Event event) {
        this.id = new AttendanceId(user.getId(), event.getId());
        this.user = user;
        this.event = event;
    }

    public AttendanceId getId() {
        return this.id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public ResponseEnum getResponse() {
        return response;
    }

    public void setResponse(ResponseEnum response) {
        this.response = response;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Attendance [" +
        "user=" + (user != null ? user.getId() : null) + 
        ", event=" + (event != null ? event.getId() : null) + 
        ", response=" + response + 
        ", reason=" + reason + 
        ", createdAt=" + createdAt + 
        ", updatedAt=" + updatedAt + "]";
    }
}

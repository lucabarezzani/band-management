package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;

@Entity 
@Table (name = "attendances")
public class Attendance {

    @Id 
    @GeneratedValue 
    @Column(name = "attendance_id")
    private UUID id;

    @ManyToOne 
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "user_id")
    private User user;

    @ManyToOne 
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "event_id")
    private Event event;

    @Column
    @Enumerated (EnumType.STRING)
    private ResponseEnum response;

    @Column(length = 400)
    private String reason;

    @Column 
    private Boolean present;

    @Column(name = "created_at")
    @CreationTimestamp 
    private Instant createdAt;

    @Column(name = "updated_at")
    @UpdateTimestamp  
    private Instant updatedAt;

    public Attendance() {}

    public Attendance(UUID id, User user, Event event, ResponseEnum response, String reason, Boolean present,
            Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.user = user;
        this.event = event;
        this.response = response;
        this.reason = reason;
        this.present = present;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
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

    public Boolean getPresent() {
        return present;
    }

    public void setPresent(Boolean present) {
        this.present = present;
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
        return "Attendance [id=" + id + 
        ", user=" + (user != null ? user.getId() : null) + 
        ", event=" + (event != null ? event.getId() : null) + 
        ", response=" + response + 
        ", reason=" + reason + 
        ", present=" + present + 
        ", createdAt=" + createdAt + 
        ", updatedAt=" + updatedAt + "]";
    }
}

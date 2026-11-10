package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.enums.NotificationStatusEnum;
import lucabarezzani.bandmanagementbe.utils.enums.NotificationTypeEnum;

@Entity 
@Table (name = "notifications")
public class Notification {

    @Id 
    @GeneratedValue 
    @Column (name = "notification_id")
    private UUID id;

    @ManyToOne 
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "user_id")
    private User user;

    @ManyToOne 
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "event_id")
    private Event event;

    @Column(nullable = false)
    @Enumerated (EnumType.STRING)
    private NotificationTypeEnum type;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false, name = "sent_at")
    @CreationTimestamp 
    private Instant sentAt;

    @Column (nullable = false)
    @Enumerated (EnumType.STRING)
    NotificationStatusEnum status;

    public Notification() {}

    public Notification(UUID id, User user, Event event, NotificationTypeEnum type, String subject, Instant sentAt,
            NotificationStatusEnum status) {
        this.id = id;
        this.user = user;
        this.event = event;
        this.type = type;
        this.subject = subject;
        this.sentAt = sentAt;
        this.status = status;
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

    public NotificationTypeEnum getType() {
        return type;
    }

    public void setType(NotificationTypeEnum type) {
        this.type = type;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Instant getSentAt() {
        return sentAt;
    }

    public void setSentAt(Instant sentAt) {
        this.sentAt = sentAt;
    }

    public NotificationStatusEnum getStatus() {
        return status;
    }

    public void setStatus(NotificationStatusEnum status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Notification [id=" + id + 
            ", user=" + (user != null ? user.getId() : null) + 
            ", event=" + (event != null ? event.getId() : null) + 
            ", type=" + type + 
            ", subject=" + subject + 
            ", sentAt=" + sentAt + 
            ", status=" + status + "]";
    }
}

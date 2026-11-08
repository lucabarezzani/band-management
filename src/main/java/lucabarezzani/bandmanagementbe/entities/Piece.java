package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table (name = "pieces")
public class Piece {
    @Id 
    @GeneratedValue
    @Column (name = "piece_id")
    private UUID id;

    @Column (nullable = false)
    private String title;

    @Column (nullable = false)
    private String composer;

    @Column (nullable = false)
    private String arranger;

    @Column (nullable = false, name = "duration_seconds")
    private int duration;

    @Column (nullable = false, name = "score_url")
    private String scoreUrl;

    @Column (nullable = false, name = "score_public_id")
    private String scorePublicId;

    @Column (name = "created_at", updatable = false)
    @CreationTimestamp 
    private Instant createdAt;

    @Column (name = "updated_at")
    @UpdateTimestamp 
    private Instant updatedAt;

    public Piece() {}

    public Piece(String title, String composer, String arranger, int duration, String scoreUrl, String scorePublicId, Instant createdAt, Instant updatedAt) {
        this.title = title;
        this.composer = composer;
        this.arranger = arranger;
        this.duration = duration;
        this.scoreUrl = scoreUrl;
        this.scorePublicId = scorePublicId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

    public String getComposer() {
        return composer;
    }

    public void setComposer(String composer) {
        this.composer = composer;
    }

    public String getArranger() {
        return arranger;
    }

    public void setArranger(String arranger) {
        this.arranger = arranger;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getScoreUrl() {
        return scoreUrl;
    }

    public void setScoreUrl(String scoreUrl) {
        this.scoreUrl = scoreUrl;
    }

    public String getScorePublicId() {
        return scorePublicId;
    }

    public void setScorePublicId(String scorePublicId) {
        this.scorePublicId = scorePublicId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Piece [id=" + id + ", title=" + title + ", composer=" + composer + ", arranger=" + arranger
                + ", duration=" + duration + ", scoreUrl=" + scoreUrl + ", scorePublicId=" + scorePublicId
                + ", createdAt=" + createdAt + ", updatedAt=" + updatedAt + "]";
    }
}

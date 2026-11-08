package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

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

    @Column (nullable = false, name = "title")
    private String title;

    @Column (nullable = false, name = "composer")
    private String composer;

    @Column (nullable = false, name = "arranger")
    private String arranger;

    @Column (nullable = false, name = "duration_seconds")
    private int duration;

    @Column (nullable = false, name = "score_url")
    private String scoreUrl;

    @Column (nullable = false, name = "score_public_id")
    private String scorePublicId;

    @Column (nullable = false, name = "created_at")
    Instant createdAt;

    @Column (nullable = false, name = "updated_at")
    Instant updatedAt;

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

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}

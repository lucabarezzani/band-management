package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.ConcertPieceId;

@Entity 
@Table (name = "concert_pieces")
public class ConcertPieces {
    
    @EmbeddedId 
    private ConcertPieceId id = new ConcertPieceId();

    @Column (nullable = false)
    private int position;

    @Column (nullable = false, name = "created_at")
    @CreationTimestamp 
    private Instant createdAt;

    @Column (nullable = false, name = "updated_at")
    @UpdateTimestamp 
    private Instant updatedAt;

    public ConcertPieces() {}

    public ConcertPieces(ConcertPieceId id, int position, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.position = position;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public ConcertPieceId getId() {
        return id;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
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
        return "ConcertPieces [id=" + id + ", position=" + position + ", createdAt=" + createdAt + ", updatedAt="
                + updatedAt + "]";
    }
    
}

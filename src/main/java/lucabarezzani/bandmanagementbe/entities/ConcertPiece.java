package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.ConcertPieceId;

@Entity 
@Table (name = "concert_pieces")
public class ConcertPiece {
    
    @EmbeddedId 
    private ConcertPieceId id = new ConcertPieceId();

    @MapsId("concertId")
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (name ="concert_id", nullable = false)
    private Concert concert;

    @MapsId("pieceId")
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (name ="piece_id", nullable = false)
    private Piece piece;

    @Column (nullable = false)
    private int position;

    @Column (nullable = false, name = "created_at")
    @CreationTimestamp 
    private Instant createdAt;

    @Column (nullable = false, name = "updated_at")
    @UpdateTimestamp 
    private Instant updatedAt;

    public ConcertPiece() {}

    public ConcertPiece(Concert concert, Piece piece, int position, Instant createdAt, Instant updatedAt) {
        this.concert = concert;
        this.piece = piece;
        this.position = position;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public ConcertPiece(Concert concert, Piece piece, int position) {
        this.concert = concert;
        this.piece = piece;
        this.position = position;
    }

    public ConcertPieceId getId() {
        return id;
    }

    public Concert getConcert() {
        return concert;
    }

    public Piece getPiece() {
        return piece;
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
        return "ConcertPiece [id=" + id + ", position=" + position + ", createdAt=" + createdAt + ", updatedAt="
                + updatedAt + "]";
    }
    
}

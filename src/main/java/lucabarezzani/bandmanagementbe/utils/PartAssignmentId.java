package lucabarezzani.bandmanagementbe.utils;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * 
 * PartAssignmentId
 * Classe utile per mappare la doppia chiave primaria nella tabella PartAssignment.
 * La chiave si compone di pieceId invece che partId perché se usassi partId, potrei avere 2 parti per lo stesso pezzo, invece ne ho solo una
 */
@Embeddable 
public class PartAssignmentId implements Serializable {
 
    @Column(name = "user_id")
    private UUID userId;
 
    private ConcertPieceId concertPieceId;

    public PartAssignmentId() {
    }
 
    public PartAssignmentId(UUID userId, ConcertPieceId concertPieceId) {
        this.userId = userId;
        this.concertPieceId = concertPieceId;
    }
 
    public UUID getUserId() {
        return userId;
    }
 
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
 
    public ConcertPieceId getConcertPieceId() {
        return concertPieceId;
    }
 
    public void setConcertPieceId(ConcertPieceId concertPieceId) {
        this.concertPieceId = concertPieceId;
    }
 
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartAssignmentId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(concertPieceId, that.concertPieceId);
    }
 
    @Override
    public int hashCode() {
        return Objects.hash(userId, concertPieceId);
    }
}

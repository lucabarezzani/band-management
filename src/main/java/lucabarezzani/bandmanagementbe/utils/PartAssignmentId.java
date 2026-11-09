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

    private static final long serialVersionUID = 1L;
 
    @Column(name = "user_id")
    private UUID userId;
 
    @Column(name = "piece_id")
    private UUID pieceId;

    public PartAssignmentId() {
    }
 
    public PartAssignmentId(UUID userId, UUID pieceId) {
        this.userId = userId;
        this.pieceId = pieceId;
    }
 
    public UUID getUserId() {
        return userId;
    }
 
    public void setUserId(UUID userId) {
        this.userId = userId;
    }
 
    public UUID getPieceId() {
        return pieceId;
    }
 
    public void setPieceId(UUID pieceId) {
        this.pieceId = pieceId;
    }
 
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartAssignmentId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(pieceId, that.pieceId);
    }
 
    @Override
    public int hashCode() {
        return Objects.hash(userId, pieceId);
    }
}

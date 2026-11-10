package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import lucabarezzani.bandmanagementbe.utils.PartAssignmentId;

@Entity 
@Table (name = "part_assignments")
public class PartAssignment {
    
    @EmbeddedId 
    private PartAssignmentId id = new PartAssignmentId();
    
    @MapsId("userId")
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (name ="user_id")
    private User user;

    @MapsId("pieceId")
    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (name ="piece_id", nullable = false)
    private Piece piece;

    @ManyToOne(fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (name ="part_id")
    private Part part;

    @Column(nullable = false, name = "auto") // serve per capire se è stata accettata dal maestro una modifica automatica
    private Boolean auto;

    @Column (name = "created_at", updatable = false)
    @CreationTimestamp 
    private Instant createdAt;


    @Column (name = "updated_at")
    @UpdateTimestamp 
    private Instant updatedAt;

    public PartAssignment() {}

    public PartAssignment(User user, Piece piece, Part part, Boolean auto) {
        this.user = user;
        this.piece = piece;
        this.part = part;
        this.auto = auto;
    }

    public PartAssignmentId getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public Piece getPiece() {
        return piece;
    }

    public Part getPart() {
        return part;
    }

    public Boolean getAuto() {
        return auto;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void confirm() { // il maestro conferma l'assegnazione, quindi non è più automatica
        this.auto = false;
    }

    public void reassign(Part newPart) { // il maestro cambia l'assegnazione
        this.part = newPart;
        this.confirm();
    }

    @Override
    public String toString() {
        return "PartAssignment [id=" + id + 
        ", user=" + (user != null ? user.getId() : null) + 
        ", piece=" + (piece != null ? piece.getId() : null) + 
        ", part=" + (part != null ? part.getId() : null) + 
        ", auto=" + auto + 
        ", createdAt=" + createdAt + 
        ", updatedAt=" + updatedAt + "]";
    }
}

package lucabarezzani.bandmanagementbe.utils;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/**
 * 
 * ConcertPieceId
 * Classe utile per mappare la doppia chiave primaria nella tabella ConcertPieces.
 */
@Embeddable 
public class ConcertPieceId implements Serializable {
 
    @Column(name = "concert_id")
    private UUID concertId;
 
    @Column(name = "piece_id")
    private UUID pieceId;

    public ConcertPieceId() {
    }
 
    public ConcertPieceId(UUID concertId, UUID pieceId) {
        this.concertId = concertId;
        this.pieceId = pieceId;
    }
 
    public UUID getConcertId() {
        return concertId;
    }
 
    public void setConcertID(UUID concertId) {
        this.concertId = concertId;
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
        if (!(o instanceof ConcertPieceId that)) return false;
        return Objects.equals(concertId, that.concertId)
                && Objects.equals(pieceId, that.concertId);
    }
 
    @Override
    public int hashCode() {
        return Objects.hash(concertId, pieceId);
    }
}

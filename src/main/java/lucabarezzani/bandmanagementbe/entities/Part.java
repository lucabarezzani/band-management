package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity 
@Table (name = "parts", 
    uniqueConstraints = @UniqueConstraint(
               name = "uk_parts_piece_instrument_voice",
               columnNames = {"piece_id", "instrument_id", "voice"}))
public class Part {
    @Id 
    @GeneratedValue 
    @Column(name = "part_id")
    private UUID id;

    @ManyToOne (fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "piece_id")
    private Piece piece;

    @ManyToOne (fetch = FetchType.LAZY)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JoinColumn (nullable = false, name = "instrument_id")
    private Instrument instrument;
 
    @Column (nullable = false)
    private int voice;

    @Column (nullable = false, name = "pdf_url")
    private String pdfUrl;

    @Column (nullable = false, name = "pdf_public_id")
    private String pdfPublicId;

    @Column (name = "created_at", updatable = false)
    @CreationTimestamp 
    private Instant createdAt;

    @Column (name = "updated_at")
    @UpdateTimestamp 
    private Instant updatedAt;

    public Part(){}

    public Part(UUID id, Piece piece, Instrument instrument, int voice, String pdfUrl, String pdfPublicId) {
        this.id = id;
        this.piece = piece;
        this.instrument = instrument;
        this.voice = voice;
        this.pdfUrl = pdfUrl;
        this.pdfPublicId = pdfPublicId;
    }

    public UUID getId() {
        return id;
    }

    public Piece getPiece() {
        return piece;
    }

    public void setPiece(Piece piece) {
        this.piece = piece;
    }

    public Instrument getInstrument() {
        return instrument;
    }

    public void setInstrument(Instrument instrument) {
        this.instrument = instrument;
    }

    public int getVoice() {
        return voice;
    }

    public void setVoice(int voice) {
        this.voice = voice;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getPdfPublicId() {
        return pdfPublicId;
    }

    public void setPdfPublicId(String pdfPublicId) {
        this.pdfPublicId = pdfPublicId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public String toString() {
        return "Part [id=" + id
                + ", pieceId=" + (piece != null ? piece.getId() : null)
                + ", instrumentId=" + (instrument != null ? instrument.getId() : null)
                + ", voice=" + voice
                + ", pdfUrl=" + pdfUrl
                + ", createdAt=" + createdAt + "]";
    }

}

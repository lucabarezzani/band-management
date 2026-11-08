package lucabarezzani.bandmanagementbe.entities;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity 
@Table (name = "parts")
public class Part {
    @Id 
    @GeneratedValue 
    @Column(name = "part_id")
    UUID id;

    @ManyToOne 
    @JoinColumn (nullable = false, name = "piece")
    Piece piece;

    @ManyToOne 
    @JoinColumn (nullable = false, name = "instrument")
    Instrument instrument;

    @Column (nullable = false, name = "voice")
    int voice;

    @Column (nullable = false, name = "pdf_url")
    String pdfUrl;

    @Column (nullable = false, name = "pdf_public_id")
    String pdfPublicId;

    @Column (nullable = false, name = "created_at")
    Instant createdAt;

    @Column (nullable = false, name = "updated_at")
    Instant updatedAt;

    public Part(){}

    public Part(UUID id, Piece piece, Instrument instrument, int voice, String pdfUrl, String pdfPublicId,
            Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.piece = piece;
        this.instrument = instrument;
        this.voice = voice;
        this.pdfUrl = pdfUrl;
        this.pdfPublicId = pdfPublicId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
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

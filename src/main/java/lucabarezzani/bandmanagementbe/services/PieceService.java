package lucabarezzani.bandmanagementbe.services;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Piece;
import lucabarezzani.bandmanagementbe.repositories.PieceRepository;
import lucabarezzani.bandmanagementbe.utils.PieceFilters;
import lucabarezzani.bandmanagementbe.utils.exceptions.DeleteException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreatePiecePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.PiecePayload;

@Service 
public class PieceService {

    private final PieceRepository pieceRepository;

    public PieceService(PieceRepository pieceRepository) {
        this.pieceRepository = pieceRepository;
    }

    private PiecePayload getPiecePayload(Piece piece) {
        return new PiecePayload(piece.getId(),
            piece.getTitle(),
            piece.getComposer(),
            piece.getArranger(), 
            piece.getDuration(),
            piece.getScoreUrl(),
            piece.getScorePublicId(),
            piece.getCreatedAt(),
            piece.getUpdatedAt());
    }

    private static String toLikePattern(String q) {
        if (q == null || q.isBlank()) {
            return "%";
        }
        String escaped = q.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    public Page<PiecePayload> search(PieceFilters pf, Pageable pageable) {
        return pieceRepository.search(pf.composer(), pf.arranger(), toLikePattern(pf.title()), pageable).map(this::getPiecePayload);
    }

    public PiecePayload findById(UUID id) {
        return getPiecePayload(pieceRepository.findById(id).orElseThrow(() -> new NotFoundException("piece not found: " + id)));
    }

    public PiecePayload save(CreatePiecePayload payload) {
        Piece toCreate = new Piece();
        toCreate.setTitle(payload.title());
        toCreate.setArranger(payload.arranger());
        toCreate.setComposer(payload.composer());
        toCreate.setDuration(payload.duration());

        pieceRepository.save(toCreate);
        return getPiecePayload(toCreate);
    }

    @Transactional 
    public PiecePayload updatePiece(UUID id, CreatePiecePayload payload) {
        Piece found = pieceRepository.findById(id).orElseThrow(() -> new NotFoundException("piece not found: " + id));
        found.setTitle(payload.title());
        found.setArranger(payload.arranger());
        found.setComposer(payload.composer());
        found.setDuration(payload.duration());

        Piece updated = pieceRepository.saveAndFlush(found);
        return getPiecePayload(updated);
    }

    @Transactional 
    public void deletePiece(UUID id) {
        Piece found = pieceRepository.findById(id).orElseThrow(() -> new NotFoundException("piece not found: " + id));
        try {
            pieceRepository.delete(found);
        } catch (Exception ex) {
            throw new DeleteException(ex.getMessage());
        }
    }

}

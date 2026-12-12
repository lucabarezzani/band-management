package lucabarezzani.bandmanagementbe.services;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Piece;
import lucabarezzani.bandmanagementbe.repositories.PartRepository;
import lucabarezzani.bandmanagementbe.repositories.PieceRepository;
import lucabarezzani.bandmanagementbe.utils.PieceFilters;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.DeleteException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreatePiecePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.PiecePayload;

@Service 
public class PieceService {

    private final PieceRepository pieceRepository;
    private final PartRepository partRepository;

    @Resource 
    private Cloudinary cloudinary;

    public PieceService(PieceRepository pieceRepository, PartRepository partRepository) {
        this.pieceRepository = pieceRepository;
        this.partRepository = partRepository;
    }

    protected PiecePayload getPiecePayload(Piece piece) {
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
        return pieceRepository.search(toLikePattern(pf.composer()), toLikePattern(pf.arranger()), toLikePattern(pf.title()), pageable).map(this::getPiecePayload);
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

        List<String> publicIds = new ArrayList<>();
        if (found.getScorePublicId() != null) publicIds.add(found.getScorePublicId());
        partRepository.findByPieceId(id).forEach(p -> {
            if (p.getPdfPublicId() != null) publicIds.add(p.getPdfPublicId());
        });

        pieceRepository.delete(found);
        pieceRepository.flush();

        for (String publicId : publicIds) {
            try {
                cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Transactional 
    public PiecePayload updateScore(UUID id, MultipartFile file) {
        Piece found = pieceRepository.findById(id).orElseThrow(() -> new NotFoundException("piece not found: " + id));

        String oldPublicId = found.getScorePublicId();
        if (file.getContentType().equals("application/pdf")) {
            try{
                if (file.getBytes().length > 0) {
                    Map uploaded = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap("folder", "band-management/scores", "resource_type", "auto"));

                    found.setScorePublicId((String) uploaded.get("public_id"));
                    found.setScoreUrl((String) uploaded.get("secure_url"));

                    Piece saved = pieceRepository.saveAndFlush(found);
                    
                    if (oldPublicId != null)
                        cloudinary.uploader().destroy(oldPublicId, ObjectUtils.emptyMap());

                    return getPiecePayload(saved);
                }
                
                throw new BadRequestException("uploaded file must contain something at least");
            } catch (IOException ex){
                ex.printStackTrace();
                throw new RuntimeException("error while uploading the score: " + ex.getMessage());
            }
        }

        throw new BadRequestException("uploaded file must be a pdf");
    }
}

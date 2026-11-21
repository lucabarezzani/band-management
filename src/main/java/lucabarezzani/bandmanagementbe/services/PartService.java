package lucabarezzani.bandmanagementbe.services;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import jakarta.annotation.Resource;
import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.entities.Part;
import lucabarezzani.bandmanagementbe.entities.Piece;
import lucabarezzani.bandmanagementbe.repositories.InstrumentRepository;
import lucabarezzani.bandmanagementbe.repositories.PartRepository;
import lucabarezzani.bandmanagementbe.repositories.PieceRepository;
import lucabarezzani.bandmanagementbe.utils.exceptions.AlreadyExistsException;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.DeleteException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreatePartPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.PartPayload;

@Service 
public class PartService {

    private final PartRepository partRepository;
    private final PieceRepository pieceRepository;
    private final InstrumentRepository instrumentRepository;

    @Resource 
    private Cloudinary cloudinary;

    public PartService(PartRepository partRepository, PieceRepository pieceRepository, InstrumentRepository instrumentRepository) {
        this.partRepository = partRepository;
        this.pieceRepository = pieceRepository;
        this.instrumentRepository = instrumentRepository;
    }

    private PartPayload getPartPayload(Part part) {
        return new PartPayload(part.getId(), 
            part.getPiece().getId(),
            part.getInstrument().getId(),
            part.getVoice(),
            part.getPdfUrl(),
            part.getPdfPublicId(),
            part.getCreatedAt(),
            part.getUpdatedAt());
    }

    @Transactional 
    public PartPayload uploadPart(UUID pieceId, CreatePartPayload payload)  {
        Piece piece = pieceRepository.findById(pieceId).orElseThrow(() -> new NotFoundException("piece not found: " + pieceId));
        Instrument instrument = instrumentRepository.findById(payload.instrumentId()).orElseThrow(() ->
            new NotFoundException("instrument not found: " + payload.instrumentId()));

        if (!partRepository.existsByPieceIdAndInstrumentIdAndVoice(pieceId, instrument.getId(), payload.voice())) {
            if (payload.file().getContentType().equals("application/pdf")) {
                try {
                    if (!payload.file().isEmpty()) {
                        Map uploaded = cloudinary.uploader().upload(payload.file().getBytes(), ObjectUtils.asMap(
                            "folder", "band-management/parts", 
                            "resource_type", "auto"));
                        
                        Part tocreate = new Part();
                        tocreate.setInstrument(instrument);
                        tocreate.setVoice(payload.voice());
                        tocreate.setPiece(piece);
                        tocreate.setPdfPublicId((String) uploaded.get("public_id"));
                        tocreate.setPdfUrl((String) uploaded.get("secure_url"));

                        partRepository.save(tocreate);
                        return getPartPayload(tocreate);
                    } 
                    throw new BadRequestException("uploaded file must contain something at least");
                } catch (IOException ex) {
                    throw new RuntimeException("error opening file");
                }
            }
            throw new BadRequestException("uploaded file must be a pdf");
        } 
        
        throw new AlreadyExistsException(
            "another part is already uploaded for instrumentId: " + instrument.getId() + " - pieceId " + pieceId +  " - voice: " + payload.voice());
    }

    public List<PartPayload> getParts(UUID pieceId) {
        Piece piece = pieceRepository.findById(pieceId).orElseThrow(() -> new NotFoundException("piece not found: " + pieceId));

        return partRepository.findByPieceId(pieceId).stream().map(p -> getPartPayload(p)).toList();
    }

    @Transactional 
    public PartPayload updatePdf(UUID partId, MultipartFile file) {
        Part found = partRepository.findById(partId).orElseThrow(() -> new NotFoundException("part not found: " + partId));
        
        String oldPublicId = found.getPdfPublicId();
        if (file.getContentType().equals("application/pdf")) {
            try {
                if (!file.isEmpty()) {
                    Map uploaded = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                        "folder", "band-management/parts", 
                        "resource_type", "auto"));
                    
                    found.setPdfPublicId((String) uploaded.get("public_id"));
                    found.setPdfUrl((String) uploaded.get("secure_url"));

                    Part updated = partRepository.saveAndFlush(found);
                    if (oldPublicId != null) {
                        cloudinary.uploader().destroy(oldPublicId, ObjectUtils.emptyMap());
                    }
                    return getPartPayload(updated);

                } 
                throw new BadRequestException("uploaded file must contain something at least");
            } catch (IOException ex) {
                throw new RuntimeException("error opening file");
            }
        }
        throw new BadRequestException("uploaded file must be a pdf");
    }

    @Transactional 
    public void deletePart(UUID partId) {
        Part found = partRepository.findById(partId).orElseThrow(() -> new NotFoundException("part not found: " + partId));
        try {
            if (found.getPdfPublicId() != null) {
                cloudinary.uploader().destroy(found.getPdfPublicId(), ObjectUtils.emptyMap());
            }
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new RuntimeException("error while deleting pdf");
            
        }

        try {
            partRepository.delete(found);
        } catch (Exception ex) {
            throw new DeleteException(ex.getMessage());
        }

    }
}

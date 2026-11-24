package lucabarezzani.bandmanagementbe.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Part;

public interface PartRepository extends JpaRepository<Part,UUID>{

    public boolean existsByPieceIdAndInstrumentIdAndVoice(UUID pieceId, UUID instrumentId, int voice);

    public List<Part> findByPieceId(UUID pieceId);

    public List<Part> findByPieceIdInOrderByVoiceAsc(List<UUID> pieceIds);

}

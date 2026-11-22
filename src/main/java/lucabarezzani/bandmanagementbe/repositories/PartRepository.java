package lucabarezzani.bandmanagementbe.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Part;

public interface PartRepository extends JpaRepository<Part,UUID>{

    boolean existsByPieceIdAndInstrumentIdAndVoice(UUID pieceId, UUID instrumentId, int voice);

    List<Part> findByPieceId(UUID pieceId);

    List<Part> findByPieceIdInOrderByVoiceAsc(List<UUID> pieceIds);

}

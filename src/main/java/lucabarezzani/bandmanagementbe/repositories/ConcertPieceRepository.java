package lucabarezzani.bandmanagementbe.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.ConcertPiece;
import lucabarezzani.bandmanagementbe.utils.ConcertPieceId;

public interface ConcertPieceRepository extends JpaRepository<ConcertPiece,ConcertPieceId> {
    
    @EntityGraph(attributePaths = "piece")
    public List<ConcertPiece> findByConcertIdOrderByPositionAsc(UUID concertId);
}

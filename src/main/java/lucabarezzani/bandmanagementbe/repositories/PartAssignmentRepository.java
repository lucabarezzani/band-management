package lucabarezzani.bandmanagementbe.repositories;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lucabarezzani.bandmanagementbe.entities.PartAssignment;
import lucabarezzani.bandmanagementbe.utils.PartAssignmentId;

public interface PartAssignmentRepository extends JpaRepository<PartAssignment,PartAssignmentId>{

    @Query("""
        SELECT pa FROM PartAssignment pa
        JOIN FETCH pa.user u
        JOIN FETCH pa.part p
        JOIN FETCH p.instrument i
        JOIN FETCH pa.concertPiece cp
        JOIN FETCH cp.piece pc
        WHERE cp.concert.id = :concertId
        ORDER BY cp.position, i.section, i.name, p.voice, u.lastName
        """)
    public List<PartAssignment> findGridByConcertId(@Param("concertId") UUID concertId);

    @Query("""
        SELECT pa FROM PartAssignment pa
        JOIN FETCH pa.user u
        JOIN FETCH pa.part p
        JOIN FETCH p.instrument i
        JOIN FETCH pa.concertPiece cp
        JOIN FETCH cp.piece pc
        WHERE cp.concert.id = :concertId AND pc.id = :pieceId
        ORDER BY i.section, i.name, p.voice, u.lastName
        """)
    public List<PartAssignment> findGridByConcertIdAndPieceId(@Param("concertId") UUID concertId, @Param("pieceId") UUID pieceId);

    @Query("""
        SELECT pa FROM PartAssignment pa
        JOIN FETCH pa.user u
        JOIN FETCH pa.part p
        JOIN FETCH p.instrument i
        JOIN FETCH pa.concertPiece cp
        JOIN FETCH cp.piece pc
        WHERE cp.concert.id = :concertId AND u.id = :userId
        ORDER BY cp.position
        """)
    public List<PartAssignment> findMyParts(@Param("concertId") UUID concertId, @Param("userId") UUID userId);

    public List<PartAssignment> findByConcertPieceConcertId(UUID concertId);

    public List<PartAssignment> findByConcertPieceConcertIdAndAutoTrue(UUID concertId);

    public List<PartAssignment> findByConcertPieceConcertIdAndConcertPiecePieceId(UUID concertId, UUID pieceId);
}

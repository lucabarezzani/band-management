package lucabarezzani.bandmanagementbe.repositories;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lucabarezzani.bandmanagementbe.entities.Piece;

public interface PieceRepository extends JpaRepository<Piece,UUID> {

    @Query("""
        SELECT p FROM Piece p
        WHERE (:composer IS NULL OR LOWER(p.composer) LIKE :composer ESCAPE '\\')
            AND (:arranger IS NULL OR LOWER(p.arranger) LIKE :arranger  ESCAPE '\\')
            AND (:title IS NULL OR LOWER(p.title) LIKE :title ESCAPE '\\')
        """)
    public Page<Piece> search(@Param("composer")String composer,
        @Param("arranger") String arranger,
        @Param("title") String title,
        Pageable pageable);
}

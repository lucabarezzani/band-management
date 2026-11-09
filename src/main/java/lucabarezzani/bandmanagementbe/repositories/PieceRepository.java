package lucabarezzani.bandmanagementbe.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Piece;

public interface PieceRepository extends JpaRepository<Piece,UUID> {

}

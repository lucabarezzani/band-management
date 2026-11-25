package lucabarezzani.bandmanagementbe.repositories;

import lucabarezzani.bandmanagementbe.entities.Concert;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConcertRepository extends JpaRepository<Concert,UUID> {
    List<Concert> findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(Instant from, Instant to);
}

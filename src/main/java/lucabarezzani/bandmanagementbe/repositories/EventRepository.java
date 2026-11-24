package lucabarezzani.bandmanagementbe.repositories;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lucabarezzani.bandmanagementbe.entities.Event;

public interface EventRepository extends JpaRepository<Event,UUID> {

    @Query ("""
        SELECT e FROM Event e
        WHERE TYPE(e) IN :types
        AND e.startsAt >= :from AND e.startsAt < :to
        """)
    public Page<Event> search(@Param("types") Collection<Class<? extends Event>> types,
                  @Param("from") Instant from,
                  @Param("to") Instant to,
                  Pageable pageable
    );

    public List<Event> findTop5ByStartsAtGreaterThanEqualOrderByStartsAtAsc(Instant from);

}

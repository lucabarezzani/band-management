package lucabarezzani.bandmanagementbe.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Event;

public interface EventRepository extends JpaRepository<Event,UUID> {

}

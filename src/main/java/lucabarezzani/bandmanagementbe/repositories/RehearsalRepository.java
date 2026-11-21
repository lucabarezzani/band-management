package lucabarezzani.bandmanagementbe.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Rehearsal;

public interface RehearsalRepository extends JpaRepository<Rehearsal,UUID> {

}

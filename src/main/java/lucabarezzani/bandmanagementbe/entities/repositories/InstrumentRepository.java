package lucabarezzani.bandmanagementbe.entities.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Instrument;

public interface InstrumentRepository extends JpaRepository<Instrument,UUID> {

}

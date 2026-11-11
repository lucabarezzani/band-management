package lucabarezzani.bandmanagementbe.repositories;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;


public interface InstrumentRepository extends JpaRepository<Instrument,UUID> {

    public List<Instrument>findBySectionOrderByNameAsc(SectionEnum section);
}

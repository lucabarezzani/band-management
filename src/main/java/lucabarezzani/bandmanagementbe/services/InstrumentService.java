package lucabarezzani.bandmanagementbe.services;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.repositories.InstrumentRepository;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.InstrumentPayload;

@Service 
public class InstrumentService {
    private final InstrumentRepository instrumentRepository;

    public InstrumentService(InstrumentRepository instrumentRepository) {
        this.instrumentRepository = instrumentRepository;
    }

    private InstrumentPayload getInstrumentPayload(Instrument i) {
        return new InstrumentPayload(
            i.getId(),
            i.getName(),
            i.getSection(),
            i.getCreatedAt(),
            i.getUpdatedAt()
        );
    }

    public InstrumentPayload save(CreateInstrumentPayload cip) {
        Instrument toCreate = new Instrument();
        toCreate.setName(cip.name());
        toCreate.setSection(cip.section());
        
        instrumentRepository.save(toCreate);
        return getInstrumentPayload(toCreate);
    }

    public List<InstrumentPayload> getInstruments(SectionEnum section) {
        List<Instrument> instruments = section != null
            ? instrumentRepository.findBySectionOrderByNameAsc(section)
            : instrumentRepository.findAll();

        return instruments.stream().map(i -> getInstrumentPayload(i)).toList();
    }

    public Instrument findById(UUID instrumentId) {
        return instrumentRepository.findById(instrumentId)
            .orElseThrow(() -> new NotFoundException("Instrument not found: " + instrumentId));
    }

    public InstrumentPayload getInstrument(UUID instrumentId) {
        return getInstrumentPayload(findById(instrumentId));
    }
}

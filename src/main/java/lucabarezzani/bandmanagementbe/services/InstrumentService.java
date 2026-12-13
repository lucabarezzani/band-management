package lucabarezzani.bandmanagementbe.services;

import java.util.List;
import java.util.UUID;

import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Instrument;
import lucabarezzani.bandmanagementbe.repositories.InstrumentRepository;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.DeleteException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.InstrumentPayload;

@Service 
public class InstrumentService {
    private final UserRepository userRepository;
    private final InstrumentRepository instrumentRepository;

    public InstrumentService(InstrumentRepository instrumentRepository, UserRepository userRepository) {
        this.instrumentRepository = instrumentRepository;
        this.userRepository = userRepository;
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

    @Transactional
    public InstrumentPayload updateInstrument(UUID instrumentId, UpdateInstrumentPayload  payload) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
            .orElseThrow(() -> new NotFoundException("instrument with id " + instrumentId + " not found"));

        instrument.setName(payload.name());
        instrument.setSection(payload.section());

        Instrument updated = instrumentRepository.saveAndFlush(instrument);

        return getInstrumentPayload(updated);
    }

    @Transactional
    public void deleteInstrument(UUID instrumentId) {
        Instrument instrument = instrumentRepository.findById(instrumentId)
            .orElseThrow(() -> new NotFoundException("instrument with id " + instrumentId + " not found"));
        try {
            if (userRepository.existsByInstrumentId(instrumentId)) throw new BadRequestException("instrument assigned to some members");
            instrumentRepository.delete(instrument);
        } catch (Exception ex) {
            throw new DeleteException(ex.getMessage());
        }
    }
}

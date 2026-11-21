package lucabarezzani.bandmanagementbe.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Concert;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.ConcertRepository;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateConcertPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

@Service 
public class ConcertService {
    private ConcertRepository concertRepository;
    private EventService eventService;

    public ConcertService (ConcertRepository concertRepository, EventService eventService) {
        this.concertRepository = concertRepository;
        this.eventService = eventService;
    }

    public EventPayload save(CreateConcertPayload payload, User currentUser) {
        Concert tocreate = new Concert();
        eventService.applyCommonFields(tocreate, payload);
        tocreate.setSiaeStatus(payload.siaeStatus());
        tocreate.setUniform(payload.uniform());
        tocreate.setCreatedBy(currentUser);

        concertRepository.save(tocreate);
        return eventService.getEventPayload(tocreate);
    }

    @Transactional 
    public EventPayload update(UUID rId, CreateConcertPayload payload) {
        Concert found = concertRepository.findById(rId).orElseThrow(() -> new NotFoundException("concert with id " + rId +  " is not found"));

        eventService.applyCommonFields(found,payload);
        found.setSiaeStatus(payload.siaeStatus());
        found.setUniform(payload.uniform());

        Concert updated = concertRepository.saveAndFlush(found);
        return eventService.getEventPayload(updated);
    }
}

package lucabarezzani.bandmanagementbe.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Rehearsal;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.RehearsalRepository;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateRehearsalPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

@Service 
public class RehearsalService {
    private RehearsalRepository rRepository;
    private EventService eventService;

    public RehearsalService (RehearsalRepository rRepository, EventService eventService) {
        this.rRepository = rRepository;
        this.eventService = eventService;
    }

    public EventPayload save(CreateRehearsalPayload payload, User currentUser) {
        Rehearsal tocreate = new Rehearsal();
        eventService.applyCommonFields(tocreate, payload);
        tocreate.setSection(payload.section());
        tocreate.setCreatedBy(currentUser);

        rRepository.save(tocreate);
        return eventService.getEventPayload(tocreate);
    }

    @Transactional 
    public EventPayload update(UUID rId, CreateRehearsalPayload payload) {
        Rehearsal found = rRepository.findById(rId).orElseThrow(() -> new NotFoundException("rehearsal with id " + rId +  " is not found"));

        eventService.applyCommonFields(found,payload);
        found.setSection(payload.section());

        Rehearsal updated = rRepository.saveAndFlush(found);
        return eventService.getEventPayload(updated);
    }
}

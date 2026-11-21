package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.EventService;
import lucabarezzani.bandmanagementbe.utils.EventFilters;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping ("/api/events")
public class EventController {

    private EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping()
    public Page<EventPayload> getEvents(@Valid EventFilters ef,
        Pageable pageable) {
        return eventService.search(pageable, ef);
    }

    @GetMapping("/{id}")
    public EventPayload getEvent(@PathVariable  UUID id) {
        return eventService.getById(id);
    }

    // TODO get del PDF dei servizi confermati
    
}

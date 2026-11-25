package lucabarezzani.bandmanagementbe.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.EventService;
import lucabarezzani.bandmanagementbe.utils.EventFilters;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.WeatherPayload;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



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

    @GetMapping("/confirmed/pdf")
    public ResponseEntity<byte[]> getConfirmedEventPdf(@RequestParam LocalDate from, @RequestParam LocalDate to) {
        byte[] pdf = eventService.getConfirmedEventPdf(from, to);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("confirmedEvent.pdf").build().toString())
            .body(pdf);
    }
    
    // TODO get del meteo per i servizi all'aperto
    @GetMapping("/{id}/weather")
    public WeatherPayload getWeatherInfo(@PathVariable UUID id) {
        return eventService.getWeatherInfo(id);
    }
    
    // TODO mandare una mail
    @PostMapping("/{id}/reminders")
    public String sendReminder(@PathVariable UUID id, @RequestParam TargetEnum target) {
        return entity;
    }
    

    @DeleteMapping("/{id}")
    @PreAuthorize ("hasRole('DIRECTOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEvent(@PathVariable UUID id) {
        eventService.delete(id);
    }
    
}

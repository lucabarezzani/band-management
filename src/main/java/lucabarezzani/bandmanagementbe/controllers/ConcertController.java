package lucabarezzani.bandmanagementbe.controllers;

import java.util.UUID;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.services.ConcertService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateConcertPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateSetlistPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateSiaeStatusPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.SetlistPayload;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestParam;


@RestController 
@RequestMapping("/api/concerts/")
public class ConcertController {
    
    private ConcertService concertService;

    public ConcertController (ConcertService concertService) {
        this.concertService = concertService;
    }

    @GetMapping("/{id}/setlist")
    public SetlistPayload getSetlist(@RequestParam UUID id) {
        return concertService.getSetlist(id);
    }

    @GetMapping("{id}/setlist/pdf")
    public ResponseEntity<byte[]> getSetlistPdf(@PathVariable UUID id) {
        byte[] pdf = concertService.generateSetlistPdf(id);
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_PDF)
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("setlist.pdf").build().toString())
            .body(pdf);
    }
    
    @PostMapping 
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload create(@RequestBody @Valid CreateConcertPayload payload,
        @AuthenticationPrincipal User currentUser) {
        return concertService.save(payload, currentUser);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload updateConcert(@PathVariable UUID id, @RequestBody @Valid CreateConcertPayload payload) {
        return concertService.update(id,payload);
    }

    @PutMapping("{id}/setlist")
    @PreAuthorize("hasRole('DIRECTOR')")
    public SetlistPayload updateSetlist(@PathVariable UUID id, @RequestBody @Valid UpdateSetlistPayload payload) {
        return concertService.updateSetlist(id, payload);
    }

    @PatchMapping("{id}/siae-status")
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload updateSiaeStatus(@PathVariable UUID id, @RequestBody @Valid UpdateSiaeStatusPayload payload) {
        return concertService.updateSiaeStatus(id, payload);
    }
}

package lucabarezzani.bandmanagementbe.controllers;

import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.services.RehearsalService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateRehearsalPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping ("/api/rehearsals")
public class RehearsalController {

    private RehearsalService rService;

    public RehearsalController (RehearsalService rService) {
        this.rService = rService;
    }
    
    @PostMapping 
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload create(@RequestBody @Valid CreateRehearsalPayload payload,
        @AuthenticationPrincipal User currentUser) {
        return rService.save(payload, currentUser);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload updateRehearsal(@PathVariable UUID id, @RequestBody @Valid CreateRehearsalPayload payload) {
        return rService.update(id,payload);
    }
}

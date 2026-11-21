package lucabarezzani.bandmanagementbe.controllers;

import java.util.UUID;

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
import lucabarezzani.bandmanagementbe.services.ServiceEventService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateServicePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

@RestController 
@RequestMapping("/api/services")
public class ServiceController {
    private ServiceEventService serviceService;

    public ServiceController (ServiceEventService serviceService) {
        this.serviceService = serviceService;
    }
    
    @PostMapping 
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload create(@RequestBody @Valid CreateServicePayload payload,
        @AuthenticationPrincipal User currentUser) {
        return serviceService.save(payload, currentUser);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload updateConcert(@PathVariable UUID id, @RequestBody CreateServicePayload payload) {
        return serviceService.update(id,payload);
    }
}

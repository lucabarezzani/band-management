package lucabarezzani.bandmanagementbe.controllers;

import java.util.List;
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
import lucabarezzani.bandmanagementbe.services.AttendanceService;
import lucabarezzani.bandmanagementbe.services.ServiceEventService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateServicePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.ResponsePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceResponsePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;




@RestController 
@RequestMapping("/api/services")
public class ServiceController {
    private ServiceEventService serviceService;
    private AttendanceService attendanceService;

    public ServiceController (ServiceEventService serviceService, AttendanceService attendanceService) {
        this.serviceService = serviceService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/{id}/my-response")
    public AttendanceResponsePayload getMyResponse(@PathVariable UUID id, @AuthenticationPrincipal User user) {
        return attendanceService.getMyResponse(id,user);
    }

    @GetMapping("/{id}/responses")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<AttendanceResponsePayload> getAllResponses(@PathVariable UUID id) {
        return attendanceService.getAllResponses(id);
    }

    @GetMapping("/at-risk")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<EventPayload> getServicesAtRisk() {
        return serviceService.getAtRisk();
    }
    
    @GetMapping("/{id}/quorum-check")
    @PreAuthorize("hasRole('DIRECTOR')")
    public String getMethodName(@RequestParam String param) {
        return new String();
    }
    
    @PostMapping 
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload create(@RequestBody @Valid CreateServicePayload payload,
        @AuthenticationPrincipal User currentUser) {
        return serviceService.save(payload, currentUser);
    }

    @PostMapping("/{id}/quorum-check")
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload quorumCheck(@PathVariable UUID id) {
        return serviceService.quorumCheck(id);
    }
    

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DIRECTOR')")
    public EventPayload updateConcert(@PathVariable UUID id, @RequestBody CreateServicePayload payload) {
        return serviceService.update(id,payload);
    }

    @PutMapping("/{id}/my-response")
    public AttendanceResponsePayload submitResponse(@PathVariable UUID id, @RequestBody ResponsePayload payload, @AuthenticationPrincipal User user) {
       return attendanceService.submitResponse(id,payload,user);
    }
}

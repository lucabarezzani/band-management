package lucabarezzani.bandmanagementbe.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.services.PartAssignmentService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdatePieceAssignmentsPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AssignmentPayload;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.HttpStatus;


@RestController 
@RequestMapping("/api/concerts/{id}")
public class PartAssignmentController {

    private PartAssignmentService paService;

    public PartAssignmentController(PartAssignmentService paService) {
        this.paService = paService;
    }

    @GetMapping("/assignments")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<AssignmentPayload> getAssignments(@PathVariable  UUID id) {
        return paService.getAssignments(id, null);
    }

    @GetMapping("/pieces/{pieceId}/assignments")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<AssignmentPayload> getAssignmentsByPiece(@PathVariable UUID id, @PathVariable UUID pieceId) {
        return paService.getAssignments(id, pieceId);
    }

    @GetMapping("/my-parts")
    public List<AssignmentPayload> getMyParts(@PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        return paService.getMyParts(id, currentUser);
    }

    @PostMapping("/assignments/auto")
    @PreAuthorize ("hasRole('DIRECTOR')")
    public List<AssignmentPayload> generateAutoAssignments(@PathVariable UUID id) {
        return paService.generateAutoAssignments(id);
    }

    @PostMapping("/assignments/confirm")
    @PreAuthorize ("hasRole('DIRECTOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmAssignments(@PathVariable UUID id) {
        paService.confirmAssignments(id);
    }

    @PutMapping("/pieces/{pieceId}/assignments")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<AssignmentPayload> putMethodName(@PathVariable UUID id, @PathVariable UUID pieceId, @RequestBody @Valid UpdatePieceAssignmentsPayload payload) {
        return paService.updatePieceAssignments(id, pieceId, payload);
    }

}

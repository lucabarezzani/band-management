package lucabarezzani.bandmanagementbe.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.HttpStatus;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.PartService;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreatePartPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.PartPayload;


@RestController 
@RequestMapping("/api")
public class PartController {

    private final PartService partService;

    public PartController (PartService partService) {
        this.partService = partService;
    }

    @GetMapping(path = "/pieces/{id}/parts")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<PartPayload> getParts(@PathVariable UUID id) {
        return partService.getParts(id);
    }

    // TODO manca la get per prendere le "mie" parti!

    @PostMapping(path = "/pieces/{id}/parts", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('DIRECTOR')")
    public PartPayload uploadPart(
        @PathVariable UUID id,
        @ModelAttribute @Valid CreatePartPayload payload) {
        return partService.uploadPart(id, payload);
    }

    @PutMapping(path = "/parts/{id}/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('DIRECTOR')")
    public PartPayload updatePdf(@PathVariable UUID id, @RequestParam("file") MultipartFile file) {
        return partService.updatePdf(id, file);
    }

    @DeleteMapping ("/parts/{id}") 
    @PreAuthorize ("hasRole('DIRECTOR')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePart(@PathVariable UUID id) {
        partService.deletePart(id);
    }

}

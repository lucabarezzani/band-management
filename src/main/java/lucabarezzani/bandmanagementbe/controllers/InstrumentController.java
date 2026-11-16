package lucabarezzani.bandmanagementbe.controllers;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.InstrumentService;
import lucabarezzani.bandmanagementbe.services.UserService;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.ReorderInstrumentMembersPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.UpdateInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.InstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.UserPayload;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController 
@RequestMapping("/api/instruments")
public class InstrumentController {

    private final InstrumentService instrumentService;
    private final UserService userService;

    public InstrumentController(InstrumentService instrumentService, UserService userService) {
        this.instrumentService = instrumentService;
        this.userService = userService;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public InstrumentPayload createInstrument(@RequestBody @Valid CreateInstrumentPayload instrument) {
        return instrumentService.save(instrument);
    }

    // non pagina perché generalmente gli strumenti non sono tantissimi
    @GetMapping()
    public List<InstrumentPayload> getAllInstruments(@RequestParam(required = false) SectionEnum section) {
        return instrumentService.getInstruments(section);
    }

    @GetMapping("/{id}")
    public InstrumentPayload getInstrument(@PathVariable UUID id) {
        return instrumentService.getInstrument(id);
    }

    @GetMapping("/{id}/members")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<UserPayload> getInstrumentMembers(@PathVariable UUID id) {
        return userService.getInstrumentMembers(id);
    }

    @PutMapping("/{id}/members")
    @PreAuthorize("hasRole('DIRECTOR')")
    public List<UserPayload> updateInstrumentMembers(@PathVariable UUID id, @RequestBody @Valid ReorderInstrumentMembersPayload payload) {
        return userService.updateInstrumentMembers(id, payload);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public InstrumentPayload updateInstrument(@PathVariable UUID id, @RequestBody @Valid UpdateInstrumentPayload payload) {
        return instrumentService.updateInstrument(id, payload);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteInstrument(@PathVariable UUID id) {
        instrumentService.deleteInstrument(id);
    }
}

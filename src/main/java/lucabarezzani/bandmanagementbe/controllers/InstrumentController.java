package lucabarezzani.bandmanagementbe.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lucabarezzani.bandmanagementbe.services.InstrumentService;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateInstrumentPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.InstrumentPayload;
import org.springframework.web.bind.annotation.GetMapping;


@RestController 
@RequestMapping("/api/instruments")
public class InstrumentController {

    private final InstrumentService instrumentService;

    public InstrumentController(InstrumentService instrumentService) {
        this.instrumentService = instrumentService;
    }

    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public InstrumentPayload createInstrument(@RequestBody @Valid CreateInstrumentPayload instrument) {
        return instrumentService.save(instrument);
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public List<InstrumentPayload> getMethodName(@RequestParam(required = false) SectionEnum section) {
        return instrumentService.getInstruments(section);
    }
    

}

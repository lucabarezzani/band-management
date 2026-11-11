package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

public record CreateInstrumentPayload (
    @NotBlank (message = "nome obbligatorio")
    String name,

    @NotBlank(message = "sezione obbligatoria")
    SectionEnum section
){}

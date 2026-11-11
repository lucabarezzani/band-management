package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

public record CreateInstrumentPayload (
    @NotBlank (message = "nome obbligatorio")
    String name,

    @NotNull(message = "sezione obbligatoria")
    SectionEnum section
){}

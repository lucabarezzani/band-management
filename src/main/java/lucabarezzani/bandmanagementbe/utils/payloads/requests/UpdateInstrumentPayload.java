package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

public record UpdateInstrumentPayload(
    @NotBlank (message = "name is required")
    String name,

    @NotNull(message = "section is required") 
    SectionEnum section
) {

}

package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

public record UpdateInstrumentPayload(
    @NotBlank (message = "name is required")
    String name,

    @NotBlank(message = "section is required") 
    SectionEnum section
) {

}

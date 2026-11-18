package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreatePiecePayload(
    @NotBlank(message = "title is required")
    String title,

    @NotBlank(message = "composer is required")
    String composer,

    @NotBlank(message = "arranger is required")
    String arranger,

    @NotNull (message = "duration is required")
    Integer duration
) {}

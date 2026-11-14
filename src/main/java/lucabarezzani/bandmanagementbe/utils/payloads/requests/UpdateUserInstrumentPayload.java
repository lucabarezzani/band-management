package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.util.UUID;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateUserInstrumentPayload(
    @NotNull(message = "instrumentId is required")
    UUID instrumentId,

    @NotNull(message = "sectionOrder is required")
    @Min(value = 1, message = "sectionOrder must be at least 1")
    Integer sectionOrder
) {}

package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotNull;

public record UpdateUserStatusPayload(
    @NotNull(message = "active is required")
    Boolean active
) {}

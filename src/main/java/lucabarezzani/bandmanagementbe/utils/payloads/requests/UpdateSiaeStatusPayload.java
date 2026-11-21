package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotNull;
import lucabarezzani.bandmanagementbe.utils.enums.SiaeStatusEnum;

public record UpdateSiaeStatusPayload(
    @NotNull(message = "newStatus is required")
    SiaeStatusEnum newStatus
) {}

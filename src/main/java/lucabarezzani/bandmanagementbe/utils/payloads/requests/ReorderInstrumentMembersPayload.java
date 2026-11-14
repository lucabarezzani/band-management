package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ReorderInstrumentMembersPayload(
        @NotEmpty(message = "userIds must not be empty")
        List<@NotNull(message = "userIds must not contain null values") UUID> userIds
) {}

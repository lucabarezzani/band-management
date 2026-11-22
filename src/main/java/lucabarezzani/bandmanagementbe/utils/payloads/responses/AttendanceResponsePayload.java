package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;

public record AttendanceResponsePayload(
    UUID userId,
    String name,
    UUID eventId,
    ResponseEnum response,
    String reason,
    Instant createdAt,
    Instant updatedAt
) {

}

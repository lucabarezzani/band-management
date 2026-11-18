package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

public record PiecePayload(
    UUID id,
    String title,
    String composer,
    String arranger,
    int duration,
    String scoreUrl,
    String scorePublicId,
    Instant createdAt,
    Instant updatedAt
) {

}

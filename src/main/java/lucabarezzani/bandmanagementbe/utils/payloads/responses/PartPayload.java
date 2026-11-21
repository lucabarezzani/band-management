package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

public record PartPayload(
    UUID id,
    UUID pieceId,
    UUID instrumentId,
    Integer voice,
    String pdfUrl,
    String pdfPublicId,
    Instant createdAt,
    Instant updatedAt
) {}

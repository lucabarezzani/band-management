package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

public record AssignmentPayload(
        UUID userId,
        String userFullName,
        UUID pieceId,
        String pieceTitle,
        int position,
        UUID partId,
        String instrumentName,
        int voice,
        boolean auto,
        String pdfUrl,
        Instant createdAt,
        Instant updatedAt
) {}

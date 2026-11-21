package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.util.List;
import java.util.UUID;

public record SetlistPayload(
        UUID concertId,
        String concertTitle,
        int totalDurationSeconds,
        List<SetlistItemPayload> pieces
) {
    public record SetlistItemPayload(int position, PiecePayload piece) {}
}
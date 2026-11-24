package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.util.List;
import java.util.UUID;

public record AttendanceStatsPayload(
        long closedServices,
        List<AttendanceStatRowPayload> musicians
) {
    public record AttendanceStatRowPayload(UUID userId, String firstName, String lastName, long yesCount) {}
}

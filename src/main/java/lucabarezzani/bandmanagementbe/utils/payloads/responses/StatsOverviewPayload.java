package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.util.List;

public record StatsOverviewPayload(
    long activeUsers,
    List<EventPayload> futureEvents,
    long servicesAtRisk
) {

}

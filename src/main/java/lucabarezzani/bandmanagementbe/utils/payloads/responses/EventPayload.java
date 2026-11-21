package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.Hibernate;

import com.fasterxml.jackson.annotation.JsonInclude;

import lucabarezzani.bandmanagementbe.entities.Concert;
import lucabarezzani.bandmanagementbe.entities.Event;
import lucabarezzani.bandmanagementbe.entities.Rehearsal;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.utils.enums.EventEnum;
import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceTypeEnum;
import lucabarezzani.bandmanagementbe.utils.enums.SiaeStatusEnum;
import lucabarezzani.bandmanagementbe.utils.enums.UniformEnum;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record EventPayload(
        UUID id,
        EventEnum type,
        String title,
        Instant startsAt,
        Instant meetingTime,
        String location,
        Double latitude,
        Double longitude,
        Boolean outdoor,
        String notes,
        UUID createdById,
        Instant createdAt,
        Instant updatedAt,
        RehearsalDetails rehearsal,   // solo per le prove
        ConcertDetails concert,       // solo per i concerti
        ServiceDetails service        // solo per i servizi
) {

    public record RehearsalDetails(SectionEnum section) {}

    public record ConcertDetails(SiaeStatusEnum siaeStatus, UniformEnum uniform) {}

    public record ServiceDetails(ServiceTypeEnum serviceType, Integer quorum,
                                 Instant responseDeadline,
                                 ServiceStatusEnum status, UniformEnum uniform) {}

    public static EventPayload from(Event event) {
        // Se l'evento arriva da una relazione lazy, è un proxy
        // per far funzionare lo switch sul tipo vero:
        Event e = (Event) Hibernate.unproxy(event);

        return switch (e) {
            case Rehearsal r -> of(r, EventEnum.REHEARSAL,
                    new RehearsalDetails(r.getSection()), null, null);
            case Concert c -> of(c, EventEnum.CONCERT,
                    null, new ConcertDetails(c.getSiaeStatus(), c.getUniform()), null);
            case ServiceEvent s -> of(s, EventEnum.SERVICE,
                    null, null, new ServiceDetails(s.getServiceType(), s.getQuorum(),
                            s.getResponseDeadline(), s.getStatus(), s.getUniform()));
            default -> throw new IllegalStateException("Unknown event type: " + e.getClass());
        };
    }

    // I campi comuni sono scritti una volta sola
    private static EventPayload of(Event e, EventEnum type, RehearsalDetails rehearsal,
                                   ConcertDetails concert, ServiceDetails service) {
        return new EventPayload(
                e.getId(), type, e.getTitle(), e.getStartsAt(), e.getMeetingTime(),
                e.getLocation(), e.getLatitude(), e.getLongitude(), e.getOutdoor(), e.getNotes(),
                e.getCreatedBy() != null ? e.getCreatedBy().getId() : null,
                e.getCreatedAt(), e.getUpdatedAt(), rehearsal, concert, service);
    }
}

package lucabarezzani.bandmanagementbe.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.hibernate.Hibernate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Concert;
import lucabarezzani.bandmanagementbe.entities.Event;
import lucabarezzani.bandmanagementbe.entities.Rehearsal;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.repositories.EventRepository;
import lucabarezzani.bandmanagementbe.utils.EventFilters;
import lucabarezzani.bandmanagementbe.utils.enums.EventEnum;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateEventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

@Service 
public class EventService {
    private EventRepository eventRepository;
    
    private static final ZoneId BAND_ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(2100, 1, 1);

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    private Class<? extends Event> toEntityClass(EventEnum ee) {
        switch(ee) {
            case EventEnum.CONCERT:
                return Concert.class;
            case EventEnum.SERVICE:
                return ServiceEvent.class;
            default:
                return Rehearsal.class;
        }
    }

    private EventPayload buildPayload(Event e, EventEnum type,
                                  EventPayload.RehearsalDetails rehearsal,
                                  EventPayload.ConcertDetails concert,
                                  EventPayload.ServiceDetails service) {
        return new EventPayload(
                e.getId(),
                type,
                e.getTitle(),
                e.getStartsAt(),
                e.getMeetingTime(),
                e.getLocation(),
                e.getLatitude(),
                e.getLongitude(),
                e.getOutdoor(),
                e.getNotes(),
                e.getCreatedBy() != null ? e.getCreatedBy().getId() : null,
                e.getCreatedAt(),
                e.getUpdatedAt(),
                rehearsal, concert, service);
    }

    protected EventPayload getEventPayload(Event input) {
        Event e = (Event) Hibernate.unproxy(input);

        return switch (e) {
            case Rehearsal r -> buildPayload(r, EventEnum.REHEARSAL,
                    new EventPayload.RehearsalDetails(r.getSection()), null, null);

            case Concert c -> buildPayload(c, EventEnum.CONCERT,
                    null, new EventPayload.ConcertDetails(c.getSiaeStatus(), c.getUniform()), null);

            case ServiceEvent s -> buildPayload(s, EventEnum.SERVICE,
                    null, null, new EventPayload.ServiceDetails(
                            s.getServiceType(), s.getQuorum(), s.getResponseDeadline(),
                            s.getStatus(), s.getUniform()));

            default -> throw new IllegalStateException("Unknown event type: " + e.getClass().getSimpleName());
        };
    }

    protected void applyCommonFields(Event event, CreateEventPayload payload) {
        event.setTitle(payload.title());
        event.setStartsAt(payload.startsAt());
        event.setMeetingTime(payload.meetingTime());
        event.setLocation(payload.location());
        event.setLatitude(payload.latitude());
        event.setLongitude(payload.longitude());
        event.setOutdoor(payload.outdoor());
        event.setNotes(payload.notes());
    }

    public Page<EventPayload> search(Pageable pageable, EventFilters ef) {
        List<Class<? extends Event>> types = ef.type() == null
            ? List.of(Rehearsal.class, Concert.class, ServiceEvent.class)
            : List.of(toEntityClass(ef.type()));

        Instant from = ef.from() != null ? ef.from().atStartOfDay(BAND_ZONE).toInstant() : MIN_DATE.atStartOfDay(BAND_ZONE).toInstant();
        Instant to = ef.to() != null ? ef.to().atStartOfDay(BAND_ZONE).toInstant() : MAX_DATE.atStartOfDay(BAND_ZONE).toInstant();

        return eventRepository.search(types, from, to, pageable).map(this::getEventPayload);
    }

    public EventPayload getById(UUID eventId) {
        return getEventPayload(eventRepository.findById(eventId).orElseThrow(() -> new NotFoundException("event with id " + eventId + " is not found")));
    }

    @Transactional 
    public void delete(UUID eventId) {
        Event found = eventRepository.findById(eventId).orElseThrow(() -> new NotFoundException("event with id " + eventId + " is not found"));
        eventRepository.delete(found);
    }
}

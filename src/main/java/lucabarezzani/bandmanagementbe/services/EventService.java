package lucabarezzani.bandmanagementbe.services;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.hibernate.Hibernate;
import org.openpdf.text.Document;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.Concert;
import lucabarezzani.bandmanagementbe.entities.Event;
import lucabarezzani.bandmanagementbe.entities.Rehearsal;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.repositories.AttendanceRepository;
import lucabarezzani.bandmanagementbe.repositories.ConcertRepository;
import lucabarezzani.bandmanagementbe.repositories.EventRepository;
import lucabarezzani.bandmanagementbe.repositories.ServiceEventRepository;
import lucabarezzani.bandmanagementbe.utils.Constants;
import lucabarezzani.bandmanagementbe.utils.EventFilters;
import lucabarezzani.bandmanagementbe.utils.enums.EventEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateEventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.OpenMeteoResponse;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.WeatherPayload;

@Service 
public class EventService {
    private EventRepository eventRepository;
    private ConcertRepository concertRepository;
    private ServiceEventRepository serviceRepository;
    private AttendanceRepository attendanceRepository;
    private WeatherService weatherService;

    public EventService(EventRepository eventRepository, ConcertRepository concertRepository, ServiceEventRepository serviceRepository, AttendanceRepository attendanceRepository, WeatherService weatherService) {
        this.eventRepository = eventRepository;
        this.concertRepository = concertRepository;
        this.serviceRepository = serviceRepository;
        this.attendanceRepository = attendanceRepository;
        this.weatherService = weatherService;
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

    private String periodLabel(LocalDate from, LocalDate to) {
        if (from == null && to == null) return "From today";
        if (from == null) return "Until " + Constants.LOCAL_DAY.format(to);
        if (to == null) return "From " + Constants.LOCAL_DAY.format(from);
        return "From " + Constants.LOCAL_DAY.format(from) + " to " + Constants.LOCAL_DAY.format(to);
    }

    private String participantsLabel(Event e) {
        if (e instanceof ServiceEvent s) {
            long yes = attendanceRepository.countByEventIdAndResponse(s.getId(), ResponseEnum.SI);
            return yes + " / " + s.getQuorum();
        }
        return "—";
    }

    private String getWeatherDescription(Integer weatherCode) {
        return switch (weatherCode) {
            case 0 -> "sunny";
            case Integer n when (n >= 1 && n <= 3) -> "windy";
            case 45, 48 -> "foggy";
            case Integer n when (n >= 51 && n <= 67) -> "rainy";
            case Integer n when (n >= 71 && n <= 77) -> "snowy";
            case Integer n when (n >= 80 && n <= 82) -> "rainy";
            case Integer n when (n >= 95) -> "thunderstorm";
            default -> "Condizione sconosciuta";
        };
    }

    private Boolean getRainWarning(Integer weatherCode) {
        return switch (weatherCode) {
            case 0 -> false;   // Sereno
            case Integer n when (n >= 1 && n <= 3) -> false;  // Nuvoloso
            case 45, 48 -> true;  // Nebbia (potrebbe piovere)
            case Integer n when (n >= 51 && n <= 67) -> true;  // Pioggia
            case Integer n when (n >= 71 && n <= 77) -> true;  // Neve
            case Integer n when (n >= 80 && n <= 82) -> true;  // Rovesci
            case Integer n when (n >= 95) -> true;  // Temporale
            default -> false;   // Condizione sconosciuta
        };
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

        Instant from = ef.from() != null ? ef.from().atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MIN_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();
        Instant to = ef.to() != null ? ef.to().plusDays(1).atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MAX_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();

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

    public byte[] getConfirmedEventPdf(LocalDate from, LocalDate to) {
        Instant fromInstant = from != null ? from.atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MIN_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();
        Instant toInstant = to != null ? to.plusDays(1).atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MAX_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();
        
        List<Concert> upcomingConcerts = concertRepository.findByStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(fromInstant, toInstant);
        List<ServiceEvent> upcomingEvents = serviceRepository.findByStatusAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(ServiceStatusEnum.CONFERMATO, fromInstant, toInstant);

        List<Event> confirmedEvents = new ArrayList<>();
        confirmedEvents.addAll(upcomingConcerts);
        confirmedEvents.addAll(upcomingEvents);
        confirmedEvents.sort(Comparator.comparing(Event::getStartsAt));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document document = new Document(PageSize.A4.rotate());
        PdfWriter.getInstance(document, out);
        document.open();

        Font titleFont = new Font(Font.HELVETICA, 16, Font.BOLD);
        Font headerFont = new Font(Font.HELVETICA, 10, Font.BOLD);
        Font cellFont = new Font(Font.HELVETICA, 10);

        document.add(new Paragraph("Eventi confermati", titleFont));
        document.add(new Paragraph(periodLabel(from, to), cellFont));
        document.add(new Paragraph(" "));

        if (confirmedEvents.isEmpty()) {
            document.add(new Paragraph("Nessun evento confermato nel periodo selezionato.", cellFont));
        } else {
            PdfPTable table = new PdfPTable(new float[]{2, 1.2f, 1.5f, 5, 4, 2});
            table.setWidthPercentage(100);
            table.setHeaderRows(1);   // ripete l'intestazione su ogni pagina

            for (String header : List.of("Data", "Ora", "Tipo", "Titolo", "Luogo", "Partecipanti")) {
                PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                cell.setBackgroundColor(new Color(230, 230, 230));
                table.addCell(cell);
            }

            for (Event e : confirmedEvents) {
                table.addCell(new Phrase(Constants.DAY.format(e.getStartsAt()), cellFont));
                table.addCell(new Phrase(Constants.HOUR.format(e.getStartsAt()), cellFont));
                table.addCell(new Phrase(e instanceof Concert ? "Concerto" : "Servizio", cellFont));
                table.addCell(new Phrase(e.getTitle(), cellFont));
                table.addCell(new Phrase(e.getLocation(), cellFont));
                table.addCell(new Phrase(participantsLabel(e), cellFont));
            }
            document.add(table);
        }

        document.close();

        return out.toByteArray();
    }

    public WeatherPayload getWeatherInfo(UUID eventId) {
        Event found = eventRepository.findById(eventId).orElseThrow(() -> new NotFoundException("event with id " + eventId + " is not found"));
        if (found.getOutdoor() && found.getLatitude() != null && found.getLongitude() != null) {
            OpenMeteoResponse.Hourly response = weatherService.getHourlyForecast(found.getLatitude(), found.getLongitude(), found.getStartsAt());

            return new WeatherPayload(
                true,
                null,
                response.temperature().getFirst(),
                response.precipitationProbability().getFirst(),
                response.windSpeed().getFirst(),
                getWeatherDescription(response.weatherCode().getFirst()),
                getRainWarning(response.weatherCode().getFirst())
            );
        }

        return new WeatherPayload(
            false,
            "data is not found or event is indoor",
            null,
            null,
            null,
            null,
            null
        );
    }

}

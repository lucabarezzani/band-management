package lucabarezzani.bandmanagementbe.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.entities.Attendance;
import lucabarezzani.bandmanagementbe.entities.Event;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.AttendanceRepository;
import lucabarezzani.bandmanagementbe.repositories.ServiceEventRepository;
import lucabarezzani.bandmanagementbe.utils.AttendanceId;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.ResponsePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceResponsePayload;

@Service 
public class AttendanceService {

    private ServiceEventRepository seRepository;
    private AttendanceRepository attendanceRepository;

    private static final ZoneId BAND_ZONE = ZoneId.of("Europe/Rome");
    private static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    private static final LocalDate MAX_DATE = LocalDate.of(2100, 1, 1);

    public AttendanceService(ServiceEventRepository seRepository, AttendanceRepository attendanceRepository) {
        this.seRepository = seRepository;
        this.attendanceRepository = attendanceRepository;
    }

    // questo mi serve perché nel metodo "me" l'utente lo ho già, e uso quello per evitare lazyinizializationexception
    private AttendanceResponsePayload getAttendanceResponsePayload(Attendance attendance, User user) {
        return new AttendanceResponsePayload(
            attendance.getId().getUserId(),
            user != null ? user.getFirstName() + " " + user.getLastName()
                : attendance.getUser().getFirstName() + " " + attendance.getUser().getLastName(),
            attendance.getId().getEventId(),
            attendance.getResponse(),
            attendance.getReason(),
            attendance.getCreatedAt(),
            attendance.getUpdatedAt()
        );
    }

    private AttendanceResponsePayload getAttendanceResponsePayload(Attendance attendance) {
        return getAttendanceResponsePayload(attendance, null);
    }

    public AttendanceResponsePayload submitResponse(UUID eventId, ResponsePayload payload, User user) {
        ServiceEvent event = seRepository.findById(eventId).orElseThrow(() -> new NotFoundException("service with id " + eventId + " is not found"));

        if (event.getResponseDeadline().isAfter(Instant.now())) {
            Attendance attendance = attendanceRepository.findById(new AttendanceId(user.getId(), eventId)).orElse(new Attendance());
            attendance.setResponse(payload.response());
            attendance.setReason(payload.reason());

            attendanceRepository.save(attendance);
            
            return getAttendanceResponsePayload(attendance);
        }
        throw new BadRequestException("you cannot answer to this event: the dedline is in the past");
    }

    public AttendanceResponsePayload getMyResponse(UUID eventId, User user) {
        if (!seRepository.existsById(eventId))
            throw new NotFoundException("service with id " + eventId + " is not found");

        return getAttendanceResponsePayload(attendanceRepository.findById(new AttendanceId(user.getId(), eventId))
            .orElseThrow(() -> new NotFoundException("attendance is not found. You still have to answer to this event")),
            user);
    }

    public List<AttendanceResponsePayload> getAllResponses(UUID eventId) {
        if (!seRepository.existsById(eventId))
            throw new NotFoundException("service with id " + eventId + " is not found");

        return attendanceRepository.findByEventIdOrderByUserLastNameAsc(eventId).stream().map(this::getAttendanceResponsePayload).toList();
    }

    public List<AttendanceResponsePayload> getMyResponses(User user, LocalDate from, LocalDate to) {
        Instant fromI = from != null ? from.atStartOfDay(BAND_ZONE).toInstant() : MIN_DATE.atStartOfDay(BAND_ZONE).toInstant();
        Instant toI = to != null ? to.atStartOfDay(BAND_ZONE).toInstant() : MAX_DATE.atStartOfDay(BAND_ZONE).toInstant();
        
        return attendanceRepository.findByUserIdAndEventStartsAtGreaterThanEqualAndEventStartsAtLessThanOrderByEventStartsAtDesc(user.getId(), fromI, toI)
                .stream().map(this::getAttendanceResponsePayload).toList();
    }
}

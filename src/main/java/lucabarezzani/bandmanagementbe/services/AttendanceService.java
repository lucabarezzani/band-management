package lucabarezzani.bandmanagementbe.services;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.entities.Attendance;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.AttendanceRepository;
import lucabarezzani.bandmanagementbe.repositories.ServiceEventRepository;
import lucabarezzani.bandmanagementbe.utils.AttendanceId;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.ResponsePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceResponsePayload;
import lucabarezzani.bandmanagementbe.utils.Constants;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;

@Service 
public class AttendanceService {

    private ServiceEventRepository seRepository;
    private AttendanceRepository attendanceRepository;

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

        if (event.getResponseDeadline().isAfter(Instant.now()) && event.getStatus().equals(ServiceStatusEnum.IN_ATTESA)) {
            Attendance attendance = attendanceRepository.findById(new AttendanceId(user.getId(), eventId)).orElseGet(() -> new Attendance(user, event));
            attendance.setResponse(payload.response());
            attendance.setReason(payload.reason());

            Attendance updated = attendanceRepository.saveAndFlush(attendance);
            
            return getAttendanceResponsePayload(updated);
        }
        throw new BadRequestException("you cannot answer to this event: the dedline is in the past or the event has already been confirmed/rejected");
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
        Instant fromI = from != null ? from.atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MIN_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();
        Instant toI = to != null ? to.plusDays(1).atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MAX_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();
        
        return attendanceRepository.findByUserIdAndEventStartsAtGreaterThanEqualAndEventStartsAtLessThanOrderByEventStartsAtDesc(user.getId(), fromI, toI)
                .stream().map(this::getAttendanceResponsePayload).toList();
    }
}

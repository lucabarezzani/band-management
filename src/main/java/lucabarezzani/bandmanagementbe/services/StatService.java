package lucabarezzani.bandmanagementbe.services;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import lucabarezzani.bandmanagementbe.repositories.AttendanceRepository;
import lucabarezzani.bandmanagementbe.repositories.EventRepository;
import lucabarezzani.bandmanagementbe.repositories.ServiceEventRepository;
import lucabarezzani.bandmanagementbe.repositories.UserRepository;
import lucabarezzani.bandmanagementbe.utils.AttendanceStatsFilter;
import lucabarezzani.bandmanagementbe.utils.Constants;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceStatsPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.StatsOverviewPayload;

@Service 
public class StatService {

    private UserRepository userRepository;
    private EventRepository eventRepository;
    private ServiceEventRepository serviceRepository;
    private EventService eventService;
    private AttendanceRepository attendanceRepository;

    public StatService(UserRepository userRepository, EventRepository eventRepository, ServiceEventRepository serviceRepository, EventService eventService, AttendanceRepository attendanceRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.serviceRepository = serviceRepository;
        this.eventService = eventService;
        this.attendanceRepository = attendanceRepository;
    }

    public StatsOverviewPayload getOverview() {
        long activeUsers = userRepository.countByActiveTrue();

        List<EventPayload> future5Events = eventRepository.findTop5ByStartsAtGreaterThanEqualOrderByStartsAtAsc(Instant.now())
            .stream()
            .map(eventService::getEventPayload)
            .toList();

        long servicesUnderQuorum = serviceRepository.countPendingBelowQuorum(ServiceStatusEnum.IN_ATTESA, ResponseEnum.SI, Instant.now());
        
        return new StatsOverviewPayload(activeUsers, future5Events, servicesUnderQuorum);
    }

    public AttendanceStatsPayload getAttendanceStats(AttendanceStatsFilter asf) {
        Instant now = Instant.now();
        Instant from = asf.from() != null ? asf.from().atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MIN_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();
        Instant to = asf.to() != null ? asf.to().plusDays(1).atStartOfDay(Constants.BAND_ZONE).toInstant() : Constants.MAX_DATE.atStartOfDay(Constants.BAND_ZONE).toInstant();

        long closedServices = serviceRepository.countByResponseDeadlineBeforeAndStartsAtGreaterThanEqualAndStartsAtLessThan(now, from, to);

        return new AttendanceStatsPayload(closedServices, attendanceRepository.countYesOnClosedServices(ResponseEnum.SI, now, from, to, asf.instrumentId()));
}

}

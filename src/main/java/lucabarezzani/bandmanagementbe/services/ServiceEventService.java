package lucabarezzani.bandmanagementbe.services;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.AttendanceRepository;
import lucabarezzani.bandmanagementbe.repositories.ServiceEventRepository;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.exceptions.BadRequestException;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateServicePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

@Service 
public class ServiceEventService {

    private static final ZoneId BAND_ZONE = ZoneId.of("Europe/Rome");

    private ServiceEventRepository serviceRepository;
    private AttendanceRepository attendanceRepository;
    private EventService eventService;

    public ServiceEventService (ServiceEventRepository serviceRepository, EventService eventService, AttendanceRepository attendanceRepository) {
        this.serviceRepository = serviceRepository;
        this.eventService = eventService;
        this.attendanceRepository = attendanceRepository;
    }

    public EventPayload save(CreateServicePayload payload, User currentUser) {
        ServiceEvent tocreate = new ServiceEvent();
        eventService.applyCommonFields(tocreate, payload);
        tocreate.setServiceType(payload.serviceType());
        tocreate.setQuorum(payload.quorum());
        tocreate.setResponseDeadline(payload.responseDeadline());
        // creo di default in attesa
        if (payload.status() == null)
            tocreate.setStatus(ServiceStatusEnum.IN_ATTESA);
        else tocreate.setStatus(payload.status());
        tocreate.setUniform(payload.uniform());
        tocreate.setCreatedBy(currentUser);

        serviceRepository.save(tocreate);
        return eventService.getEventPayload(tocreate);
    }

    @Transactional 
    public EventPayload update(UUID serviceId, CreateServicePayload payload) {
        ServiceEvent found = serviceRepository.findById(serviceId).orElseThrow(() -> new NotFoundException("service with id " + serviceId +  " is not found"));

        eventService.applyCommonFields(found,payload);
        found.setServiceType(payload.serviceType());
        found.setQuorum(payload.quorum());
        found.setResponseDeadline(payload.responseDeadline());
        if (payload.status() != null)
            found.setStatus(payload.status());
        found.setUniform(payload.uniform());

        ServiceEvent updated = serviceRepository.saveAndFlush(found);
        return eventService.getEventPayload(updated);
    }

    public List<EventPayload> getAtRisk() {
        Instant inOneMonth = Instant.now().atZone(BAND_ZONE).plusMonths(1).toInstant();

        return serviceRepository.findPendingBelowQuorum(ServiceStatusEnum.IN_ATTESA, ResponseEnum.SI, Instant.now(), inOneMonth)
            .stream()
            .map(eventService::getEventPayload)
            .toList();
    }

    // TODO invio email
    @Transactional
    public EventPayload quorumCheck(UUID serviceId) {
        ServiceEvent found = serviceRepository.findById(serviceId).orElseThrow(() -> new NotFoundException("concert with id " + serviceId +  " is not found"));

        if (found.getStartsAt().isAfter(Instant.now())) {
            if (found.getStatus().equals(ServiceStatusEnum.IN_ATTESA)) {
                long attendance = attendanceRepository.countByEventIdAndResponse(serviceId, ResponseEnum.SI);

                found.setStatus(found.getQuorum() < attendance ? ServiceStatusEnum.ANNULLATO : ServiceStatusEnum.CONFERMATO);

                ServiceEvent updated = serviceRepository.saveAndFlush(found);
                return eventService.getEventPayload(updated);

            }

            throw new BadRequestException("the service' status is not pending. Update to the status is not allowed");
        }

        throw new BadRequestException("the service is already passed");
    }
}

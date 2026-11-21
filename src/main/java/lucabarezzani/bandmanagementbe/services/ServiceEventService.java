package lucabarezzani.bandmanagementbe.services;

import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.repositories.ServiceEventRepository;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.exceptions.NotFoundException;
import lucabarezzani.bandmanagementbe.utils.payloads.requests.CreateServicePayload;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.EventPayload;

@Service 
public class ServiceEventService {
    private ServiceEventRepository serviceRepository;
    private EventService eventService;

    public ServiceEventService (ServiceEventRepository serviceRepository, EventService eventService) {
        this.serviceRepository = serviceRepository;
        this.eventService = eventService;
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
    public EventPayload update(UUID rId, CreateServicePayload payload) {
        ServiceEvent found = serviceRepository.findById(rId).orElseThrow(() -> new NotFoundException("concert with id " + rId +  " is not found"));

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
}

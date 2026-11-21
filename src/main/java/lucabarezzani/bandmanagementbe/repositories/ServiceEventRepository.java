package lucabarezzani.bandmanagementbe.repositories;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.ServiceEvent;

public interface ServiceEventRepository extends JpaRepository<ServiceEvent,UUID>{
    
}

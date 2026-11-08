package lucabarezzani.bandmanagementbe.entities.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.PartAssignment;
import lucabarezzani.bandmanagementbe.utils.PartAssignmentId;

public interface PartAssignmentRepository extends JpaRepository<PartAssignment,PartAssignmentId>{

}

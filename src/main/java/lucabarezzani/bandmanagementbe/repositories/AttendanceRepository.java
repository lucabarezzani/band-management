package lucabarezzani.bandmanagementbe.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import lucabarezzani.bandmanagementbe.entities.Attendance;
import lucabarezzani.bandmanagementbe.utils.AttendanceId;

public interface AttendanceRepository extends JpaRepository<Attendance,AttendanceId> {

    @EntityGraph(attributePaths = "user")
    public List<Attendance> findByEventIdOrderByUserLastNameAsc(UUID eventId);

    @EntityGraph(attributePaths = "user")
    List<Attendance> findByUserIdAndEventStartsAtGreaterThanEqualAndEventStartsAtLessThanOrderByEventStartsAtDesc(UUID userId, Instant from, Instant to);
}

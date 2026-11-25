package lucabarezzani.bandmanagementbe.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lucabarezzani.bandmanagementbe.entities.ServiceEvent;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;

public interface ServiceEventRepository extends JpaRepository<ServiceEvent,UUID>{
    
    @Query("""
        SELECT s FROM ServiceEvent s
        WHERE s.status = :pending
          AND s.startsAt > :now
          AND s.responseDeadline < :soon
          AND (SELECT COUNT(a) FROM Attendance a
               WHERE a.event = s AND a.response = :yes) < s.quorum
        ORDER BY s.startsAt
        """)
    public List<ServiceEvent> findPendingBelowQuorum(
        @Param("pending") ServiceStatusEnum pending,
        @Param("yes") ResponseEnum yes,
        @Param("now") Instant now,
        @Param("soon") Instant soon
    );

    @Query("""
        SELECT COUNT(s) FROM ServiceEvent s
        WHERE s.status = :pending
          AND s.startsAt > :now
          AND (SELECT COUNT(a) FROM Attendance a
               WHERE a.event = s AND a.response = :yes) < s.quorum
        """)
    public long countPendingBelowQuorum(
        @Param("pending") ServiceStatusEnum pending,
        @Param("yes") ResponseEnum yes,
        @Param("now") Instant now
    );

    public long countByResponseDeadlineBeforeAndStartsAtGreaterThanEqualAndStartsAtLessThan(
        Instant now, Instant from, Instant to
    );

    List<ServiceEvent> findByStatusAndStartsAtGreaterThanEqualAndStartsAtLessThanOrderByStartsAtAsc(
        ServiceStatusEnum status, Instant from, Instant to
    );
}

package lucabarezzani.bandmanagementbe.repositories;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lucabarezzani.bandmanagementbe.entities.Attendance;
import lucabarezzani.bandmanagementbe.utils.AttendanceId;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceStatsPayload;

public interface AttendanceRepository extends JpaRepository<Attendance,AttendanceId> {

    @EntityGraph(attributePaths = "user")
    public List<Attendance> findByEventIdOrderByUserLastNameAsc(UUID eventId);

    @EntityGraph(attributePaths = "user")
    public List<Attendance> findByUserIdAndEventStartsAtGreaterThanEqualAndEventStartsAtLessThanOrderByEventStartsAtDesc(UUID userId, Instant from, Instant to);

    @Query("""
        SELECT new lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceStatsPayload.AttendanceStatRowPayload(
                u.id, u.firstName, u.lastName, COUNT(a))
        FROM User u
        LEFT JOIN Attendance a ON a.user = u
                AND a.response = :yes
                AND a.event.id IN (
                        SELECT s.id FROM ServiceEvent s
                        WHERE s.responseDeadline < :now
                          AND s.startsAt >= :from AND s.startsAt < :to)
        WHERE u.active = true
          AND u.instrument IS NOT NULL
          AND (:instrumentId IS NULL OR u.instrument.id = :instrumentId)
        GROUP BY u.id, u.firstName, u.lastName
        ORDER BY COUNT(a) DESC, u.lastName, u.firstName
        """)
    public List<AttendanceStatsPayload.AttendanceStatRowPayload> countYesOnClosedServices(
        @Param("yes") ResponseEnum yes,
        @Param("now") Instant now,
        @Param("from") Instant from,
        @Param("to") Instant to,
        @Param("instrumentId") UUID instrumentId
    );

    long countByEventIdAndResponse(UUID eventId, ResponseEnum response);
}

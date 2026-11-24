package lucabarezzani.bandmanagementbe.repositories;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import lucabarezzani.bandmanagementbe.entities.User;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;
import lucabarezzani.bandmanagementbe.utils.payloads.responses.AttendanceStatsPayload;

public interface UserRepository extends JpaRepository<User,UUID> {

    public Optional<User> findById(UUID id);
    
    public Optional<User> findByUsername(String username);

    public boolean existsByUsername(String username);

    @Query("""
        SELECT u FROM User u
        LEFT JOIN u.instrument i
        WHERE (:role IS NULL OR u.role = :role)
          AND (:instrumentId IS NULL OR i.id = :instrumentId)
          AND (:active IS NULL OR u.active = :active)
          AND (LOWER(u.firstName) LIKE :pattern ESCAPE '\\'
               OR LOWER(u.lastName) LIKE :pattern ESCAPE '\\'
               OR LOWER(u.username) LIKE :pattern ESCAPE '\\'
               OR LOWER(u.email) LIKE :pattern ESCAPE '\\')
        """)
    public Page<User> search(@Param("role") ApplicationRoleEnum role,
            @Param("instrumentId") UUID instrumentId,
            @Param("active") Boolean active,
            @Param("pattern") String pattern,
            Pageable pageable
    );

    @Query("""
        SELECT MAX(u.sectionOrder)
        FROM User u
        JOIN u.instrument i
        WHERE i.id = :instrumentId
        """)
    public Optional<Integer> findMaxSectionOrder(@Param("instrumentId") UUID instrumentId);

    public List<User> findByInstrumentIdAndActiveTrueOrderBySectionOrderAsc(UUID instrumentId);

    public List<User> findByActiveTrueAndInstrumentIsNotNullOrderBySectionOrderAsc();

    public long countByActiveTrue();
}

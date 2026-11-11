package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

public record UserPayload(
    UUID id,
    String username, 
    String email,
    String firstName,
    String lastName,
    String phone,
    String avatarUrl,
    String avatarPublicId,
    ApplicationRoleEnum role,
    Boolean active,
    UUID instrumentId,
    Integer sectionOrder,
    Instant registeredAt,
    Instant updatedAt
) {}

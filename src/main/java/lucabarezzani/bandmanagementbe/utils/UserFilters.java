package lucabarezzani.bandmanagementbe.utils;

import java.util.UUID;

import jakarta.validation.constraints.Size;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

public record UserFilters (
    ApplicationRoleEnum role,
    UUID instrumentId,
    Boolean active,

    @Size(max = 50, message = "search can be 50 chars maximum")
    String q
) {}

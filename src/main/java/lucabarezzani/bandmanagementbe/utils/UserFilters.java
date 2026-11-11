package lucabarezzani.bandmanagementbe.utils;

import java.util.UUID;

import jakarta.validation.constraints.Size;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

public record UserFilters (
    ApplicationRoleEnum role,
    UUID instrumentId,
    Boolean active,

    @Size(max = 50, message = "La ricerca può contenere al massimo 50 caratteri")
    String q
) {}

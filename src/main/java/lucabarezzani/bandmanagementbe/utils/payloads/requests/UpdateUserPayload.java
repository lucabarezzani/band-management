package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.util.UUID;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

public record UpdateUserPayload(
    @NotBlank(message = "email is required")
    @Email (message = "email must be an email")
    String email,

    @NotBlank(message = "firstName is required")
    String firstName,

    @NotBlank(message = "lastName is required")
    String lastName,

    @Pattern(regexp = "^\\+?[0-9]{6,15}$", message = "telephone number not valid")
    String phone,
    
    @NotNull(message = "role is required")
    ApplicationRoleEnum role,
    UUID instrumentId
) {
    @AssertTrue(message = "instrument is required if the role is MUSICIAN or null (defaults MUSICIAN)")
    public boolean isInstrumentValid() {
        boolean isMusician = role == null || role == ApplicationRoleEnum.MUSICIAN;
        return !isMusician || instrumentId != null;
    }
}

package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.util.UUID;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

public record CreateUserPayload (
    @NotBlank(message = "username is required") 
    String username,

    @NotBlank(message = "email is required")
    @Email (message = "email must be an email")
    String email,

    @NotBlank(message = "password is required")
    @Size(min = 8, message = "password must be at least 8 chars long")
    String password,

    @NotBlank(message = "firstName is required")
    String firstName,

    @NotBlank(message = "lastName is required")
    String lastName,

    @Pattern(regexp = "^\\+?[0-9]{6,15}$", message = "telephone number not valid")
    String phone,
    
    ApplicationRoleEnum role,
    UUID instrumentId
){
    @AssertTrue(message = "instrument is required if the role is MUSICIAN or null (defaults MUSICIAN)")
    public boolean isInstrumentValid() {
        boolean isMusician = role == null || role == ApplicationRoleEnum.MUSICIAN;
        return !isMusician || instrumentId != null;
    }
}

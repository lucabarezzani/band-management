package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateMyProfilePayload(
    @NotBlank(message = "email is required")
    @Email (message = "email must be an email")
    String email,

    @NotBlank(message = "firstName is required")
    String firstName,

    @NotBlank(message = "lastName is required")
    String lastName,

    @Pattern(regexp = "^\\+?[0-9]{6,15}$", message = "telephone number not valid")
    String phone
) {}

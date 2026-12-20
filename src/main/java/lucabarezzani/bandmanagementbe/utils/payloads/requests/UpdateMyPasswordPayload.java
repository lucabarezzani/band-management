package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateMyPasswordPayload(
    @NotBlank 
    String oldPassword,

    @NotBlank 
    @Size(min = 8, message = "password must be at least 8 chars long")
    String newPassword
) {}

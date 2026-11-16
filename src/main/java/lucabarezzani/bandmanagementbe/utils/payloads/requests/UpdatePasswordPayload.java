package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;

public record UpdatePasswordPayload(
    @NotBlank 
    String oldPassword,

    @NotBlank 
    String newPassword
) {}

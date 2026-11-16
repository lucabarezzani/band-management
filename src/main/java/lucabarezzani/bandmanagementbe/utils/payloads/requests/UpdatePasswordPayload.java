package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdatePasswordPayload(
    @NotNull 
    @NotBlank 
    String oldPassword,

    @NotNull 
    @NotBlank 
    String newPassword
) {}

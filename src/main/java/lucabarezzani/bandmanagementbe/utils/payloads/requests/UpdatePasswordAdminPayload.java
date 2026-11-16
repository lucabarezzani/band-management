package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.NotBlank;

public record UpdatePasswordAdminPayload(
    @NotBlank 
    String newPassword
) {}

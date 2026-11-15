package lucabarezzani.bandmanagementbe.utils.payloads.requests.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestPayload(
    @NotBlank(message = "username is required")
    String username,

    @NotBlank(message = "password is required")
    String password
) {}

package lucabarezzani.bandmanagementbe.utils.payloads.requests.auth;

import java.util.UUID;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestPayload(
    @NotBlank(message = "username is required")
    @Size(min = 3, max = 30, message = "username must be between 3 and 30 characters")
    @Pattern(regexp = "^[a-zA-Z0-9._-]+$",
                message = "username can only contain letters, numbers, dots, hyphens and underscores")
    String username,

    // Massimo 72: BCrypt ignora i caratteri oltre il 72esimo byte.
    @NotBlank(message = "password is required")
    @Size(min = 8, max = 72, message = "password must be between 8 and 72 characters")
    String password,

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    @Size(max = 100)
    String email,

    @NotBlank(message = "firstName is required")
    @Size(max = 50)
    String firstName,

    @NotBlank(message = "lastName is required")
    @Size(max = 50)
    String lastName,

    // Facoltativo; se presente, formato internazionale tipo +393331234567
    @Pattern(regexp = "^\\+?[0-9]{6,15}$", message = "telephone number not valid")
    String phone,

    @NotNull(message = "instrumentId is required")
    UUID instrumentId
) {}

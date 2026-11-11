package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lucabarezzani.bandmanagementbe.utils.enums.ApplicationRoleEnum;

public record CreateUserPayload (
    @NotBlank(message = "username è obbligatorio") 
    String username,

    @NotBlank(message = "la mail è obbligatoria")
    @Email 
    String email,

    @NotBlank(message = "la password è obbligatoria")
    String password,

    @NotBlank(message = "nome obbligatorio")
    String firstName,

    @NotBlank(message = "cognome obbligatorio")
    String lastName,

    String phone,
    ApplicationRoleEnum role,
    String instrumentId,
    Integer sectionOrder
){}

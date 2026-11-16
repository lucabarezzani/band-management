package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateAvatarPayload (
    @NotBlank 
    String name,

    @NotNull
    MultipartFile file
){}

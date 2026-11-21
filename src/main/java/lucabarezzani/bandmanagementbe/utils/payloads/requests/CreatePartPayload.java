package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreatePartPayload(
        @NotNull(message = "instrumentId is required")
        UUID instrumentId,

        @NotNull(message = "voice is required")
        @Min(value = 1, message = "voice must be at least 1")
        Integer voice,

        @NotBlank(message = "label is required")
        @Size(max = 50, message = "label can be at most 50 characters")
        String label,

        @NotNull(message = "file is required")
        MultipartFile file
) {}

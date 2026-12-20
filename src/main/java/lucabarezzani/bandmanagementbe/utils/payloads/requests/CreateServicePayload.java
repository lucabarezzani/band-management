package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.time.Instant;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceStatusEnum;
import lucabarezzani.bandmanagementbe.utils.enums.ServiceTypeEnum;
import lucabarezzani.bandmanagementbe.utils.enums.UniformEnum;

public record CreateServicePayload(
    @NotBlank(message = "title is required")
        @Size(max = 100, message = "title can be at most 100 characters")
        String title,

        @NotNull(message = "startsAt is required")
        Instant startsAt,

        Instant meetingTime,

        @NotBlank(message = "location is required")
        @Size(max = 200, message = "location can be at most 200 characters")
        String location,

        @DecimalMin(value = "-90.0", message = "latitude must be between -90 and 90")
        @DecimalMax(value = "90.0", message = "latitude must be between -90 and 90")
        @NotNull
        Double latitude,

        @DecimalMin(value = "-180.0", message = "longitude must be between -180 and 180")
        @DecimalMax(value = "180.0", message = "longitude must be between -180 and 180")
        @NotNull
        Double longitude,

        @NotNull(message = "outdoor is required")
        Boolean outdoor,

        @Size(max = 400, message = "notes can be at most 400 characters")
        String notes,

        @NotNull(message = "serviceType is required")
        ServiceTypeEnum serviceType,

        @NotNull(message = "quorum is required")
        @Min(value = 1, message = "quorum must be at least 1")
        Integer quorum,

        @NotNull(message = "responseDeadline is required")
        Instant responseDeadline,

        @NotNull(message = "uniform is required")
        UniformEnum uniform,

        ServiceStatusEnum status
) implements CreateEventPayload {}

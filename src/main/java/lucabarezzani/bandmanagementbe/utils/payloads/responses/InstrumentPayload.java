package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.UUID;

import lucabarezzani.bandmanagementbe.utils.enums.SectionEnum;

public record InstrumentPayload (
    UUID id,
    String name,
    SectionEnum section,
    Instant createdAt,
    Instant updatedAt
){}

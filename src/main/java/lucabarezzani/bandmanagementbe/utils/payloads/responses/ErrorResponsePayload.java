package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;

public record ErrorResponsePayload (String error, String message, Instant timestamp) {}

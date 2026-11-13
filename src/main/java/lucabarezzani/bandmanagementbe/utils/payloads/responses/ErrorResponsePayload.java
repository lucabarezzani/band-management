package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponsePayload (String message, Instant timestamp, Map<String, String> errors) {
    
    public ErrorResponsePayload(String message, Instant timestamp) {
        this(message, timestamp, null);
    }
}

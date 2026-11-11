package lucabarezzani.bandmanagementbe.utils.payloads.responses;

import java.util.UUID;

public record UserPayload(UUID id, String name, String email) {}

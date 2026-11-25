package lucabarezzani.bandmanagementbe.utils.payloads.responses;

public record WeatherPayload(
    boolean available,
    String reason,
    Double temperature,
    Integer precipitationProbability,
    Double windSpeed,
    String description,
    Boolean rainWarning
) {}

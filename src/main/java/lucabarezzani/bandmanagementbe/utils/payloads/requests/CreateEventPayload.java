package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;

public interface CreateEventPayload {
    String title();
    Instant startsAt();
    Instant meetingTime();
    String location();
    Double latitude();
    Double longitude();
    Boolean outdoor();
    String notes();

    @JsonIgnore
    @AssertTrue(message = "meetingTime must be before startsAt")
    default boolean isMeetingTimeValid() {
        return meetingTime() == null || startsAt() == null || meetingTime().isBefore(startsAt());
    }

    @JsonIgnore
    @AssertTrue(message = "latitude and longitude must be both present or both absent")
    default boolean isCoordinatesValid() {
        return (latitude() == null) == (longitude() == null);
    }
}

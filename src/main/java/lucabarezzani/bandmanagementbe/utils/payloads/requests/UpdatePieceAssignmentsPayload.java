package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record UpdatePieceAssignmentsPayload(
        @NotNull(message = "assignments is required")
        List<@NotNull(message = "assignments must not contain null values") @Valid AssignmentItem> assignments
) {
    public record AssignmentItem(
            @NotNull(message = "userId is required") UUID userId,
            @NotNull(message = "partId is required") UUID partId
    ) {}

    @JsonIgnore
    @AssertTrue(message = "a musician can appear only once")
    public boolean isWithoutDuplicateUsers() {
        return assignments == null
                || assignments.stream().map(AssignmentItem::userId).distinct().count() == assignments.size();
    }
}
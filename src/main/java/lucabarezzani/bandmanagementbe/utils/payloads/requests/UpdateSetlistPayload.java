package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateSetlistPayload(
        @NotNull(message = "pieceIds is required")
        @Size(max = 20, message = "a setlist can contain at most 50 pieces")
        List<@NotNull(message = "pieceIds must not contain null values") UUID> pieceIds
) {
    @JsonIgnore
    @AssertTrue(message = "a piece can appear only once in the setlist")
    public boolean isWithoutDuplicates() {
        return pieceIds == null || pieceIds.size() == new HashSet<>(pieceIds).size();
    }
}

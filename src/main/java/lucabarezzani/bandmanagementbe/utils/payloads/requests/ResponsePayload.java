package lucabarezzani.bandmanagementbe.utils.payloads.requests;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lucabarezzani.bandmanagementbe.utils.enums.ResponseEnum;

public record ResponsePayload(
    @NotNull  (message = "response is required") 
    ResponseEnum response,

    @Size(max = 500, message = "reason can be at most 500 characters")
    String reason
) {

    @JsonIgnore 
    @AssertTrue(message = "reason is required if the answer is NO")
    public boolean isReasonValid() {
        boolean isResponseNo = response == ResponseEnum.NO;
        return !isResponseNo || (reason != null && !reason.isBlank());
    }
}

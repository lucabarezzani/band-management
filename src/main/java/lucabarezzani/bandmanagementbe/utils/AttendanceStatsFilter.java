package lucabarezzani.bandmanagementbe.utils;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.AssertTrue;

public record AttendanceStatsFilter(
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        UUID instrumentId
) {

    @AssertTrue(message = "from must be before or equal to to")
    public boolean isRangeValid() {
        return from == null || to == null || !from.isAfter(to);
    }
}

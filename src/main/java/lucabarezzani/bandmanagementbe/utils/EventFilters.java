package lucabarezzani.bandmanagementbe.utils;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import lucabarezzani.bandmanagementbe.utils.enums.EventEnum;

public record EventFilters(
    EventEnum type,
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate from,
    
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate to
) {}

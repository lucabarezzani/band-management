package lucabarezzani.bandmanagementbe.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Set;

public class Constants {
    public static final ZoneId BAND_ZONE = ZoneId.of("Europe/Rome");
    public static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    public static final LocalDate MAX_DATE = LocalDate.of(2100, 1, 1);
    public static final DateTimeFormatter LOCAL_DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd/MM/yyyy").withZone(BAND_ZONE);
    public static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm").withZone(BAND_ZONE);
    public static final DateTimeFormatter HOUR_UTC = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00").withZone(ZoneOffset.UTC);

    public static final Set<String> ALLOWED_IMG_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
}

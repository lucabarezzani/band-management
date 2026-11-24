package lucabarezzani.bandmanagementbe.utils;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

public class Constants {
    public static final ZoneId BAND_ZONE = ZoneId.of("Europe/Rome");
    public static final LocalDate MIN_DATE = LocalDate.of(2000, 1, 1);
    public static final LocalDate MAX_DATE = LocalDate.of(2100, 1, 1);

    public static final Set<String> ALLOWED_IMG_TYPES = Set.of("image/jpeg", "image/png", "image/webp");
}

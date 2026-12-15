package micropolisj.presentation.playtest.check;

import org.jspecify.annotations.Nullable;

/**
 * One defect or anomaly of a session, seen first in the given week. {@code trace} names a file of
 * the report folder, {@code picture} the image and {@code city} the city before it in there.
 */
public record Finding(
    String id,
    Check check,
    String kind,
    Severity severity,
    int week,
    @Nullable Integer x,
    @Nullable Integer y,
    int count,
    String fingerprint,
    String detail,
    @Nullable String trace,
    @Nullable String picture,
    @Nullable String city) {

  Finding withFiles(@Nullable String pictureFile, @Nullable String cityFile) {
    return new Finding(
        id,
        check,
        kind,
        severity,
        week,
        x,
        y,
        count,
        fingerprint,
        detail,
        trace,
        pictureFile,
        cityFile);
  }

  Finding again() {
    return new Finding(
        id,
        check,
        kind,
        severity,
        week,
        x,
        y,
        count + 1,
        fingerprint,
        detail,
        trace,
        picture,
        city);
  }
}

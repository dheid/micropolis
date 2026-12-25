package micropolisj.presentation.client.score.online;

import java.time.LocalDate;
import java.time.temporal.IsoFields;
import java.util.Locale;

/** How far back a list reaches, by the day on which the server took a run. */
public enum ListSpan {
  ALL,
  QUARTER,
  WEEK;

  /**
   * The name of the list of this span that a run of that day is in, as the server has it: {@code
   * all}, {@code 2027-q1} or {@code 2027-w03}.
   */
  public String pathPart(LocalDate day) {
    return switch (this) {
      case ALL -> "all";
      case QUARTER -> day.getYear() + "-q" + day.get(IsoFields.QUARTER_OF_YEAR);
      case WEEK ->
          String.format(
              Locale.ROOT,
              "%04d-w%02d",
              day.get(IsoFields.WEEK_BASED_YEAR),
              day.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR));
    };
  }
}

package micropolisj.presentation.client.text;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** Localized texts for values of the game. */
public final class GameFormats {
  private static final int WEEKS_PER_YEAR = 48;
  private static final int WEEKS_PER_MONTH = 4;

  private GameFormats() {}

  public static String funds(int funds) {
    return MessageFormat.format(GuiStrings.STRINGS.getString("funds"), funds);
  }

  @SuppressWarnings("PMD.ReplaceJavaUtilDate") // MessageFormat of the bundles needs a Date
  public static String date(int cityTime) {
    int weekOfMonth = cityTime % WEEKS_PER_MONTH;
    LocalDate day =
        LocalDate.of(
            1900 + cityTime / WEEKS_PER_YEAR,
            cityTime % WEEKS_PER_YEAR / WEEKS_PER_MONTH + 1,
            weekOfMonth * 7 + 1);
    // the bundles format with MessageFormat, which only knows java.util.Date
    Date date = Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());
    return MessageFormat.format(GuiStrings.STRINGS.getString("citytime"), date);
  }
}

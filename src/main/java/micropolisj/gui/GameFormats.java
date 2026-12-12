package micropolisj.gui;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

/** Localized texts for values of the game. */
final class GameFormats {
  private static final int WEEKS_PER_YEAR = 48;
  private static final int WEEKS_PER_MONTH = 4;

  private GameFormats() {}

  static String funds(int funds) {
    return MessageFormat.format(MainWindow.STRINGS.getString("funds"), funds);
  }

  @SuppressWarnings("PMD.ReplaceJavaUtilDate") // MessageFormat of the bundles needs a Date
  static String date(int cityTime) {
    int weekOfMonth = cityTime % WEEKS_PER_MONTH;
    LocalDate day =
        LocalDate.of(
            1900 + cityTime / WEEKS_PER_YEAR,
            cityTime % WEEKS_PER_YEAR / WEEKS_PER_MONTH + 1,
            weekOfMonth * 7 + 1);
    // the bundles format with MessageFormat, which only knows java.util.Date
    Date date = Date.from(day.atStartOfDay(ZoneId.systemDefault()).toInstant());
    return MessageFormat.format(MainWindow.STRINGS.getString("citytime"), date);
  }

  static String about(String version, String javaVersion, String javaVendor) {
    return MessageFormat.format(MainWindow.STRINGS.getString("main.version_string"), version)
        .replace("%java.version%", javaVersion)
        .replace("%java.vendor%", javaVendor);
  }
}

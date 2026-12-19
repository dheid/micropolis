package micropolisj.presentation.client.report;

import com.google.common.io.ByteSource;

/**
 * A file that goes with a report.
 *
 * @param field the field of the request that carries it ({@code report-server/src/Report.php})
 * @param name the name it is saved under
 */
public record ReportFile(String field, String name, ByteSource content) {

  static final String PICTURE = "picture";
  static final String CITY = "city";

  /** The picture of the game window as PNG. */
  static ReportFile picture(byte[] png) {
    return new ReportFile(PICTURE, "screenshot.png", ByteSource.wrap(png));
  }

  static ReportFile city(byte[] city) {
    return new ReportFile(CITY, "city.cty", ByteSource.wrap(city));
  }
}

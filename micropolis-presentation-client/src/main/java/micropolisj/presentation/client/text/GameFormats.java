package micropolisj.presentation.client.text;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

/** Localized texts for values of the game. */
public final class GameFormats {
  private static final int WEEKS_PER_YEAR = 48;
  private static final int WEEKS_PER_MONTH = 4;

  private GameFormats() {}

  /** The funds with the currency format of the chosen language and the symbol of the game. */
  public static String funds(int funds) {
    return funds(funds, LocalizedNumbers.gameLocale());
  }

  /** The funds as [locale] writes an amount of money. */
  public static String funds(int funds, Locale locale) {
    return LocalizedNumbers.money(funds, locale);
  }

  /** A change of the funds, with a sign so that a loss is not told by color alone. */
  public static String fundsChange(int change) {
    return fundsChange(change, LocalizedNumbers.gameLocale());
  }

  /** A change of the funds as [locale] writes it, with a sign. */
  public static String fundsChange(int change, Locale locale) {
    // the minus sign is as wide as the plus, unlike the hyphen
    String sign = change < 0 ? "\u2212" : sign(change);
    return sign + funds(Math.abs(change), locale);
  }

  /** A change of a number as [locale] writes it, with a sign. */
  public static String change(int change, Locale locale) {
    String sign = change < 0 ? "\u2212" : sign(change);
    return sign + LocalizedNumbers.number(Math.abs((long) change), locale);
  }

  /** A change of a number in a year, with a sign. */
  public static String perYear(int change) {
    return yearly(sign(change) + LocalizedNumbers.number(Math.abs(change)));
  }

  private static String sign(int change) {
    if (change > 0) {
      return "+";
    }
    return change < 0 ? "-" : "";
  }

  /** The year of the date, written without grouping. */
  public static String year(int cityTime) {
    return String.valueOf(1900 + cityTime / WEEKS_PER_YEAR);
  }

  private static String yearly(String change) {
    return MessageFormat.format(GuiStrings.STRINGS.getString("per_year"), change);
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

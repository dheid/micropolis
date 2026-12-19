package micropolisj.presentation.client.text;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

/** Counts, percentages and money the way a language writes them, from the JDK's CLDR data. */
public final class LocalizedNumbers {
  private static final String SWEDISH = "sv";

  private LocalizedNumbers() {}

  /**
   * The game language: the bundles follow the default locale, which {@code
   * UserSettings.applyLanguage} sets to the chosen one.
   */
  public static Locale gameLocale() {
    return Locale.getDefault(Locale.Category.FORMAT);
  }

  /** A count such as a population, grouped and written with the digits of the language. */
  public static String number(long value) {
    return number(value, gameLocale());
  }

  public static String number(long value, Locale locale) {
    return NumberFormat.getIntegerInstance(locale).format(value);
  }

  /** A ratio such as 0.5 as a percentage. */
  public static String percent(double ratio) {
    return percent(ratio, gameLocale());
  }

  public static String percent(double ratio, Locale locale) {
    return NumberFormat.getPercentInstance(locale).format(ratio);
  }

  /** An amount with the currency pattern of the language, the game's symbol, no fractions. */
  public static String money(int amount, Locale locale) {
    DecimalFormat format = (DecimalFormat) NumberFormat.getCurrencyInstance(locale);
    DecimalFormatSymbols symbols = format.getDecimalFormatSymbols();
    symbols.setCurrencySymbol(currencySymbol(locale));
    format.setDecimalFormatSymbols(symbols);
    format.setMinimumFractionDigits(0);
    format.setMaximumFractionDigits(0);
    return format.format(amount);
  }

  /** The classic dollar everywhere; Swedish keeps its krona. */
  private static String currencySymbol(Locale locale) {
    return SWEDISH.equals(locale.getLanguage()) ? "kr" : "$";
  }
}

package micropolisj.presentation.client.text;

import static com.google.common.base.Preconditions.checkNotNull;

import java.util.Locale;
import java.util.Map;

/**
 * Where the player manual of the website is, in the language of the game. English is the source and
 * the fallback for every language without a translation.
 */
public final class ManualAddress {
  private static final String ENGLISH = "https://micropolis.daniel-heid.de/manual/";
  private static final String SITE = "https://micropolis.daniel-heid.de/";

  /** The folder of the website for each language that has a manual, as the bundles name it. */
  private static final Map<String, String> FOLDERS =
      Map.of(
          "bn", "bn", "de", "de", "es", "es", "fr", "fr", "hi", "hi", "ja", "ja", "pt", "pt-br",
          "sv", "sv");

  private static final String NO_FOLDER = "";
  private static final String CHINESE = "zh";
  private static final String SIMPLIFIED_CHINESE_COUNTRY = "CN";

  private ManualAddress() {}

  /**
   * The address of the manual page that suits the locale; English where there is no translation.
   */
  public static String forLocale(Locale locale) {
    checkNotNull(locale);
    String folder = folder(locale);
    return folder.isEmpty() ? ENGLISH : SITE + folder + "/manual/";
  }

  /** The folder of the locale, or {@link #NO_FOLDER} where the manual is English only. */
  private static String folder(Locale locale) {
    String language = locale.getLanguage();
    if (CHINESE.equals(language)) {
      boolean simplified =
          locale.getCountry().isEmpty() || SIMPLIFIED_CHINESE_COUNTRY.equals(locale.getCountry());
      return simplified ? "zh-cn" : NO_FOLDER;
    }
    return FOLDERS.getOrDefault(language, NO_FOLDER);
  }
}

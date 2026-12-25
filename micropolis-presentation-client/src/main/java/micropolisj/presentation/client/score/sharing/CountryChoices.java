package micropolisj.presentation.client.score.sharing;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** The countries to choose from. */
public final class CountryChoices {

  private CountryChoices() {}

  /** "Not stated" and then every country by its name, sorted as the language sorts. */
  public static List<CountryChoice> all(Locale locale) {
    Collator collator = Collator.getInstance(locale);
    List<CountryChoice> choices = new ArrayList<>();
    choices.add(new CountryChoice("", SharingTexts.text("highscore.publish.country.none")));
    Locale.getISOCountries(Locale.IsoCountryCode.PART1_ALPHA2).stream()
        .map(code -> new CountryChoice(code, name(code, locale)))
        .sorted(Comparator.comparing(CountryChoice::name, collator::compare))
        .forEach(choices::add);
    return List.copyOf(choices);
  }

  /** The choices whose name holds the searched text. */
  public static List<CountryChoice> matching(
      List<CountryChoice> choices, String query, Locale locale) {
    String searched = query.strip().toLowerCase(locale);
    return choices.stream()
        .filter(choice -> choice.name().toLowerCase(locale).contains(searched))
        .toList();
  }

  /** The name of the country with this ISO 3166 code in the language of the locale. */
  public static String name(String code, Locale locale) {
    return new Locale.Builder().setRegion(code).build().getDisplayCountry(locale);
  }
}

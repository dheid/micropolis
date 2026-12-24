package micropolisj.presentation.client.photo;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.LocalizedNumbers;

/**
 * The line below a picture of the city: its name, year, population and city class, as they were
 * when the picture was made.
 *
 * @param cityName the name of the city, empty for a city that has none yet
 * @param cityTime the date in weeks of the simulation
 * @param population the number of inhabitants
 * @param cityClass the size class, 0 for a village
 */
public record PhotoCaption(String cityName, int cityTime, int population, int cityClass) {
  /** The line in the language of {@code locale}; a city without a name is left out. */
  public String line(Locale locale) {
    ResourceBundle texts = ResourceBundle.getBundle("strings.GuiStrings", locale);
    ResourceBundle classes = ResourceBundle.getBundle("strings.CityStrings", locale);
    String key = cityName.isBlank() ? "photo.caption.unnamed" : "photo.caption";
    String people =
        format(
            texts.getString("photo.people"),
            locale,
            population,
            LocalizedNumbers.number(population, locale));
    return format(
        texts.getString(key),
        locale,
        cityName,
        GameFormats.year(cityTime),
        people,
        classes.getString("class." + cityClass));
  }

  private static String format(String pattern, Locale locale, Object... values) {
    return new MessageFormat(pattern, locale).format(values);
  }
}

package micropolisj.presentation.client.status;

import java.text.MessageFormat;
import java.util.Optional;
import java.util.ResourceBundle;
import micropolisj.gameplay.evaluation.SizeClass;
import micropolisj.presentation.client.text.GuiStrings;
import micropolisj.presentation.client.text.LocalizedBundle;
import micropolisj.presentation.client.text.LocalizedNumbers;

/**
 * How far a city is from its next class, as the texts of the player's locale: caption and value of
 * the status bar, the whole sentence for tooltip and screen reader, and the share of the way from
 * the class of the city to the next one, from 0 to 1.
 */
public record CityClassProgress(String label, String value, String description, float share) {
  private static final ResourceBundle CITY_STRINGS = new LocalizedBundle("strings.CityStrings");

  /**
   * The progress of a city with this class and population; empty for the largest class and while
   * nobody is counted, as in a city that was just loaded. The class follows the population only at
   * the yearly evaluation, so a population can be beyond the next limit already.
   */
  static Optional<CityClassProgress> towardsNext(int cityClass, int population) {
    if (cityClass >= SizeClass.LARGEST || population <= 0) {
      return Optional.empty();
    }
    int target = SizeClass.smallestPopulationOf(cityClass + 1);
    if (population >= target) {
      String reached = className(SizeClass.forPopulation(population));
      return Optional.of(
          new CityClassProgress(
              reached,
              GuiStrings.STRINGS.getString("main.progress_reached"),
              format("main.progress_reached_description", reached),
              1));
    }
    String next = className(cityClass + 1);
    String missing = LocalizedNumbers.number(target - population);
    int start = SizeClass.smallestPopulationOf(cityClass);
    return Optional.of(
        new CityClassProgress(
            format("main.progress_label", next),
            format("main.progress_value", missing),
            format("main.progress_description", missing, next),
            Math.clamp((float) (population - start) / (target - start), 0, 1)));
  }

  private static String className(int cityClass) {
    return CITY_STRINGS.getString("class." + cityClass);
  }

  private static String format(String key, Object... arguments) {
    return MessageFormat.format(GuiStrings.STRINGS.getString(key), arguments);
  }
}

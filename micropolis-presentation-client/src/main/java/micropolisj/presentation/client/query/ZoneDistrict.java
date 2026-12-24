package micropolisj.presentation.client.query;

import static micropolisj.presentation.client.query.ZoneLevel.rated;

import java.text.MessageFormat;
import java.util.List;
import java.util.Optional;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.ZoneRatings;
import micropolisj.presentation.client.district.DistrictAverages;
import micropolisj.presentation.client.district.DistrictStatistics;
import micropolisj.presentation.client.district.Districts;
import micropolisj.presentation.client.text.GuiStrings;

/**
 * What the district of a queried tile is like on average, in the levels of the query.
 *
 * @param heading the district by its number, empty where there is none
 * @param levels density, land value, crime and pollution of the district, in this order; empty
 *     where there is none
 */
public record ZoneDistrict(String heading, List<ZoneLevel> levels) {
  /** For a tile without a district, and for the classic mode, which has none. */
  public static final ZoneDistrict NONE = new ZoneDistrict("", List.of());

  public ZoneDistrict {
    levels = List.copyOf(levels);
  }

  /** The district of the tile in column {@code x} and row {@code y} of the city. */
  public static ZoneDistrict atTile(MapSource city, GameMode mode, int x, int y) {
    if (mode != GameMode.MODERN) {
      return NONE;
    }
    Districts districts = Districts.divide(city.tiles());
    int number = districts.districtAt(x, y);
    if (number == 0) {
      return NONE;
    }
    return from(DistrictStatistics.averagesOf(districts, city.overlays()).get(number - 1));
  }

  private static ZoneDistrict from(DistrictAverages averages) {
    return new ZoneDistrict(
        MessageFormat.format(GuiStrings.STRINGS.getString("query.district"), averages.district()),
        List.of(
            rated(
                ZoneMeasure.DENSITY, ZoneRatings.ofPopulationDensity(averages.populationDensity())),
            rated(ZoneMeasure.VALUE, ZoneRatings.ofLandValue(averages.landValue())),
            rated(ZoneMeasure.CRIME, ZoneRatings.ofCrime(averages.crime())),
            rated(ZoneMeasure.POLLUTION, ZoneRatings.ofPollution(averages.pollution()))));
  }

  /** What the district is like in this measure, empty where it has no average of it. */
  public Optional<ZoneLevel> levelOf(ZoneMeasure measure) {
    return levels.stream().filter(level -> level.measure() == measure).findFirst();
  }

  /** The district as a sentence of its own for a screen reader; empty where there is none. */
  String spoken() {
    return levels.isEmpty() ? "" : ". " + heading + ". " + ZoneLevel.spoken(levels);
  }
}

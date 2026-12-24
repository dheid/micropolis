package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.view.OverlayView;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** What the query tool names as the causes of what it finds at a place. */
class ZoneCausesTest {
  private static final int X = 30;
  private static final int Y = 30;

  /** The pollution from which on the query explains a place. */
  private static final int MIN_POLLUTION = 10;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  @Test
  void namesNothingForEmptyGround() {
    assertThat(city.getZoneQuery().statusAt(X, Y).getCauses()).isEmpty();
  }

  @Test
  void blamesMissingPowerForAZoneWithoutIt() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);

    assertThat(city.getZoneQuery().statusAt(X, Y).getCauses()).contains(ZoneCause.NO_POWER);
  }

  @Test
  void blamesMissingPowerOnTheEdgeOfTheZoneToo() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);

    assertThat(city.getZoneQuery().statusAt(X + 1, Y + 1).getCauses()).contains(ZoneCause.NO_POWER);
  }

  @Test
  void doesNotBlamePowerForAPoweredZone() {
    City town = TownFixture.town(1);
    TownFixture.tick(town, 40);

    assertThat(town.getZoneQuery().statusAt(25, 23).getCauses()).doesNotContain(ZoneCause.NO_POWER);
  }

  @Test
  void doesNotBlamePowerOnTheEdgeOfAZoneWhoseCenterIsPowered() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
    city.getCityMap().setTilePower(X, Y, /* power= */ true);

    assertThat(zoneTilesCauses()).doesNotContain(ZoneCause.NO_POWER);
  }

  private List<ZoneCause> zoneTilesCauses() {
    List<ZoneCause> causes = new ArrayList<>();
    for (int dy = -1; dy <= 1; dy++) {
      for (int dx = -1; dx <= 1; dx++) {
        causes.addAll(city.getZoneQuery().statusAt(X + dx, Y + dy).getCauses());
      }
    }
    return causes;
  }

  @Test
  void blamesIndustryForPollutionAtAHome() {
    Factories.place(city, X + 3, Y - 3);
    Factories.place(city, X + 3, Y);
    Factories.place(city, X + 3, Y + 3);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, X, Y);
    parts.getScans().scanLand(0);

    assertThat(city.getZoneQuery().statusAt(X, Y).getCauses()).contains(ZoneCause.INDUSTRY_NEARBY);
  }

  @Test
  void everyPollutedPlaceHasACause() {
    Factories.place(city, X + 4, Y);
    Factories.place(city, X + 4, Y + 3);
    parts.getScans().scanLand(0);

    assertThat(pollutedPlacesWithoutCause()).isEmpty();
  }

  private List<CityLocation> pollutedPlacesWithoutCause() {
    OverlayView pollution = city.getMapSource().overlays().pollution();
    List<CityLocation> unexplained = new ArrayList<>();
    for (int y = 0; y < city.getCityMap().getHeight(); y++) {
      for (int x = 0; x < city.getCityMap().getWidth(); x++) {
        if (pollution.valueAt(x, y) >= MIN_POLLUTION
            && city.getZoneQuery().statusAt(x, y).getCauses().isEmpty()) {
          unexplained.add(new CityLocation(x, y));
        }
      }
    }
    return unexplained;
  }
}

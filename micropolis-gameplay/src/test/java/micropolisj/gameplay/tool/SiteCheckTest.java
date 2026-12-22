package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.route.TripRoads;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** A zone with its center at 30,30 covers the columns and rows 29 to 31. */
class SiteCheckTest {

  private final City city = TownFixture.flatCity(1);

  SiteCheckTest() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);
  }

  private SiteCheck site() {
    return new SiteCheck(city.getToolTarget());
  }

  @Test
  void missesRoadAndPowerOnEmptyLand() {
    assertThat(site().missingAt(30, 30)).containsExactly(SiteNeed.ROAD, SiteNeed.POWER);
  }

  @Test
  void findsARoadBesideTheZone() {
    TownFixture.buildOk(city, MicropolisTool.ROADS, 32, 30);

    assertThat(site().missingAt(30, 30)).doesNotContain(SiteNeed.ROAD);
  }

  @Test
  void findsARailBesideTheZoneWithoutTheStationRule() {
    city.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);
    TownFixture.buildOk(city, MicropolisTool.RAIL, 30, 28);

    assertThat(site().missingAt(30, 30)).doesNotContain(SiteNeed.ROAD);
  }

  @Test
  void countsARoadAtACornerAsTheTripsDo() {
    TownFixture.buildOk(city, MicropolisTool.ROADS, 32, 32);

    assertThat(site().missingAt(30, 30).contains(SiteNeed.ROAD))
        .isEqualTo(new TripRoads(city.getToolTarget()).startAround(30, 30) == -1);
  }

  @Test
  void asksForNothingWithTheRuleOff() {
    city.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ false);

    assertThat(site().missingAt(30, 30)).isEmpty();
  }

  @Test
  void asksForNothingInTheClassicMode() {
    city.getSettings().setMode(GameMode.CLASSIC);
    city.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);

    assertThat(site().missingAt(30, 30)).isEmpty();
  }

  @Test
  void changesNoTile() {
    TownFixture.buildOk(city, MicropolisTool.WIRE, 28, 30);
    char[][] before = city.getCityMap().getTiles();
    char[][] copy = new char[before.length][];
    for (int row = 0; row < before.length; row++) {
      copy[row] = before[row].clone();
    }

    site().missingAt(30, 30);

    assertThat(city.getCityMap().getTiles()).isDeepEqualTo(copy);
  }

  @Test
  void drawsNoRandomNumber() {
    site().missingAt(30, 30);

    assertThat(city.getToolTarget().getRandom().nextLong())
        .isEqualTo(TownFixture.flatCity(1).getToolTarget().getRandom().nextLong());
  }
}

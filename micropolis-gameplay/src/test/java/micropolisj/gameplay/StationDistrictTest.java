package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.tool.SiteCheck;
import micropolisj.gameplay.tool.SiteNeed;
import micropolisj.gameplay.tool.StationReach;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** What the player learns of the district that a station at 30/30 serves on foot. */
class StationDistrictTest {

  private static final int STATION = 30;

  /** The farthest center of a zone in reach, six tiles from the side of the station to its own. */
  private static final int LAST = STATION + 8;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  StationDistrictTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.TRAIN_STATION, STATION, STATION);
    parts.getMap().setTilePower(STATION, STATION, /* power= */ true);
  }

  /** Building switches the power grid, which has no plant here, so the power is set afterwards. */
  private void zoneAt(int x) {
    TownFixture.buildOk(city, MicropolisTool.COMMERCIAL, x, STATION);
    parts.getMap().setTilePower(x, STATION, /* power= */ true);
    parts.getMap().setTilePower(STATION, STATION, /* power= */ true);
  }

  private List<CityLocation> markedZones() {
    return List.copyOf(new StationReach(city.getToolTarget()).zonesAround(STATION, STATION));
  }

  @Test
  void theMapShowsNoMissingRoadInReach() {
    zoneAt(LAST);

    assertThat(city.getZoneQuery().zonesWithoutRoad()).isEmpty();
  }

  @Test
  void theMapShowsAMissingRoadBeyondIt() {
    zoneAt(LAST + 1);

    assertThat(city.getZoneQuery().zonesWithoutRoad())
        .containsExactly(new CityLocation(LAST + 1, STATION));
  }

  @Test
  void theSiteOfAZoneInReachNeedsNoRoad() {
    assertThat(new SiteCheck(city.getToolTarget()).missingAt(LAST, STATION))
        .doesNotContain(SiteNeed.ROAD);
  }

  @Test
  void theSiteOfAZoneBeyondItNeedsARoad() {
    assertThat(new SiteCheck(city.getToolTarget()).missingAt(LAST + 1, STATION))
        .contains(SiteNeed.ROAD);
  }

  @Test
  void theQueryMissesNoRoadInReach() {
    zoneAt(LAST);

    assertThat(city.getZoneQuery().statusAt(LAST, STATION).getCauses())
        .doesNotContain(ZoneCause.NO_ROAD, ZoneCause.NO_ROAD_OR_STATION);
  }

  @Test
  void theToolMarksTheZonesInReach() {
    zoneAt(LAST);

    assertThat(markedZones()).containsExactly(new CityLocation(LAST, STATION));
  }

  @Test
  void theToolMarksNoZoneBeyondIt() {
    zoneAt(LAST + 1);

    assertThat(markedZones()).isEmpty();
  }

  @Test
  void theToolMarksNoZoneWithTheRuleOff() {
    zoneAt(LAST);
    parts.getSettings().switchRule(CityRule.WALK_TO_STATIONS, /* on= */ false);

    assertThat(markedZones()).isEmpty();
  }
}

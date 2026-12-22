package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/**
 * A plant at 20,30 covers the columns 19 to 22, the asked zone at 30,30 the columns 29 to 31, so
 * that a connection has to fill the columns 23 to 28.
 */
class SiteCheckPowerTest {

  private final City city = TownFixture.flatCity(1);

  SiteCheckPowerTest() {
    city.getSettings().setMode(GameMode.MODERN);
    city.getSettings().switchRule(CityRule.ZONES_NEED_ROADS, /* on= */ true);
    TownFixture.buildOk(city, MicropolisTool.POWERPLANT, 20, 30);
  }

  private void wire(int fromX, int toX, int row) {
    for (int x = fromX; x <= toX; x++) {
      TownFixture.buildOk(city, MicropolisTool.WIRE, x, row);
    }
  }

  private SiteCheck site() {
    return new SiteCheck(city.getToolTarget());
  }

  @Test
  void findsThePlantThroughALine() {
    wire(23, 28, 30);

    assertThat(site().missingAt(30, 30)).containsExactly(SiteNeed.ROAD);
  }

  @Test
  void missesPowerWhenTheLineIsCut() {
    wire(23, 28, 30);
    city.getCityMap().setTile(25, 30, TileConstants.DIRT);

    assertThat(site().missingAt(30, 30)).contains(SiteNeed.POWER);
  }

  @Test
  void findsThePlantThroughOtherZones() {
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 24, 30);
    TownFixture.buildOk(city, MicropolisTool.RESIDENTIAL, 27, 30);

    assertThat(site().missingAt(30, 30)).containsExactly(SiteNeed.ROAD);
  }

  @Test
  void doesNotCountALineAtACorner() {
    wire(22, 28, 28);

    assertThat(site().missingAt(30, 30)).contains(SiteNeed.POWER);
  }

  @Test
  void answersAtTheEdgeOfTheMap() {
    assertThat(site().missingAt(0, 0)).containsExactly(SiteNeed.ROAD, SiteNeed.POWER);
  }

  @Test
  void answersAgainAfterAnEarlierQuestion() {
    wire(23, 28, 30);
    SiteCheck site = site();
    site.missingAt(30, 30);

    assertThat(site.missingAt(30, 30)).containsExactly(SiteNeed.ROAD);
  }
}

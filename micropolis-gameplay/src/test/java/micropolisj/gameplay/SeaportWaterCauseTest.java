package micropolisj.gameplay;

import static micropolisj.foundation.map.TileConstants.RIVER;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.gameplay.view.ZoneCause;
import org.junit.jupiter.api.Test;

/** What the query says about a seaport under {@link CityRule#SEA_TRADE_NEEDS_WATER}. */
class SeaportWaterCauseTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);
  private final City city = new City(parts);

  SeaportWaterCauseTest() {
    parts.getSettings().setMode(GameMode.MODERN);
    TownFixture.buildOk(city, MicropolisTool.SEAPORT, X, Y);
  }

  /** The causes at a corner of the seaport, away from its center. */
  private List<ZoneCause> causes() {
    return city.getZoneQuery().statusAt(X + 2, Y + 2).getCauses();
  }

  @Test
  void namesMissingWaterForAnInlandSeaport() {
    assertThat(causes()).contains(ZoneCause.PORT_WITHOUT_WATER);
  }

  @Test
  void namesNoMissingWaterAtTheWater() {
    parts.getMap().setTile(X + 3, Y, RIVER);

    assertThat(causes()).doesNotContain(ZoneCause.PORT_WITHOUT_WATER);
  }

  @Test
  void namesNoMissingWaterWithTheRuleOff() {
    parts.getSettings().switchRule(CityRule.SEA_TRADE_NEEDS_WATER, /* on= */ false);

    assertThat(causes()).doesNotContain(ZoneCause.PORT_WITHOUT_WATER);
  }

  @Test
  void namesNoMissingWaterWithoutPortTrade() {
    parts.getSettings().switchRule(CityRule.PORT_TRADE, /* on= */ false);

    assertThat(causes()).doesNotContain(ZoneCause.PORT_WITHOUT_WATER);
  }

  @Test
  void namesNoMissingWaterInTheClassicMode() {
    parts.getSettings().setMode(GameMode.CLASSIC);

    assertThat(causes()).doesNotContain(ZoneCause.PORT_WITHOUT_WATER);
  }
}

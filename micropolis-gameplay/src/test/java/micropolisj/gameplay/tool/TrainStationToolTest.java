package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.City;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The tool of the train station exists only with its rule (#1145). */
class TrainStationToolTest {

  private final City city = TownFixture.flatCity(1);

  private void modern() {
    city.getSettings().setMode(GameMode.MODERN);
  }

  private void buildStation() {
    TownFixture.build(city, MicropolisTool.TRAIN_STATION, 10, 10);
  }

  private int tile(int x, int y) {
    return city.getCityMap().getTile(x, y);
  }

  @Test
  void needsTheTrainStationRuleOfBit57() {
    assertThat(MicropolisTool.TRAIN_STATION.getRule().map(CityRule::getBit)).contains(57);
  }

  @Test
  void buildsNineTiles() {
    modern();
    buildStation();

    assertThat(new int[] {tile(9, 9), tile(10, 10), tile(11, 11)})
        .containsExactly(1110, TileConstants.TRAIN_STATION, 1118);
  }

  @Test
  void charges1500() {
    modern();
    int funds = city.getBudget().getTotalFunds();
    buildStation();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds - 1500);
  }

  @Test
  void chargesNothingWhileTheRuleIsOff() {
    modern();
    city.getSettings().switchRule(CityRule.TRAIN_STATIONS, /* on= */ false);
    int funds = city.getBudget().getTotalFunds();
    buildStation();

    assertThat(city.getBudget().getTotalFunds()).isEqualTo(funds);
  }

  @Test
  void isRefusedInTheClassicMode() {
    buildStation();

    assertThat(tile(10, 10)).isEqualTo((int) TileConstants.DIRT);
  }

  @Test
  void isClearedByTheBulldozerAsAWhole() {
    modern();
    buildStation();
    TownFixture.buildOk(city, MicropolisTool.BULLDOZER, 9, 11);

    assertThat(tile(11, 9)).isBetween((int) TileConstants.TINYEXP, TileConstants.TINYEXP + 8);
  }
}

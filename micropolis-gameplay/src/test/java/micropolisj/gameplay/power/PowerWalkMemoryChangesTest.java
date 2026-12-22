package micropolisj.gameplay.power;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.TileConstants;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The changes of the map and of the rules after which a walk is no repeat. */
class PowerWalkMemoryChangesTest {
  private static final List<CityLocation> PLANTS = List.of(new CityLocation(10, 10));

  private final CityParts parts = TownFixture.flatParts(1);
  private final PowerWalkMemory memory = new PowerWalkMemory(parts.getMap(), parts.getSettings());

  private boolean isRepeatAfter(Runnable change) {
    memory.record(700, PLANTS);
    memory.setSufficed(true);
    change.run();
    return memory.isRepeat(700, PLANTS);
  }

  private void setTile(char tile) {
    parts.getMap().setTile(11, 10, tile);
  }

  private boolean isRepeatAfterSwitchingOff(CityRule rule) {
    parts.getSettings().setMode(GameMode.MODERN);
    return isRepeatAfter(() -> parts.getSettings().switchRule(rule, /* on= */ false));
  }

  @Test
  void walksAgainForABuiltLine() {
    assertThat(isRepeatAfter(() -> setTile(TileConstants.LHPOWER))).isFalse();
  }

  @Test
  void walksAgainForACutLine() {
    setTile(TileConstants.LHPOWER);

    assertThat(isRepeatAfter(() -> setTile(TileConstants.DIRT))).isFalse();
  }

  @Test
  void walksAgainForAPlantOfAnotherKindAtTheSamePlace() {
    setTile(TileConstants.POWERPLANT);

    assertThat(isRepeatAfter(() -> setTile(TileConstants.NUCLEAR))).isFalse();
  }

  @Test
  void walksAgainForAChangedWholeMap() {
    assertThat(isRepeatAfter(() -> parts.getMapEvents().wholeMapChanged())).isFalse();
  }

  @Test
  void walksAgainForTheSwitchedOrderOfTheWalk() {
    assertThat(isRepeatAfterSwitchingOff(CityRule.NEAREST_POWER_FIRST)).isFalse();
  }

  @Test
  void walksAgainForTheSwitchedSeparationOfTheGrids() {
    assertThat(isRepeatAfterSwitchingOff(CityRule.SEPARATE_POWER_GRIDS)).isFalse();
  }
}

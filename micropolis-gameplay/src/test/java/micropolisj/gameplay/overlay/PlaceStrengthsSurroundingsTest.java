package micropolisj.gameplay.overlay;

import static micropolisj.foundation.map.TileConstants.FOUNTAIN;
import static micropolisj.foundation.map.TileConstants.RIVER;
import static micropolisj.foundation.map.TileConstants.WOODS;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.CityParts;
import micropolisj.gameplay.TownFixture;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.ZoneStrength;
import org.junit.jupiter.api.Test;

/** Water and green around a zone count from four tiles on, at most four tiles away. */
class PlaceStrengthsSurroundingsTest {
  private static final int X = 30;
  private static final int Y = 30;

  private final CityParts parts = TownFixture.flatParts(1);

  /** The strengths of a place with {@code count} tiles of a kind in a column beside it. */
  private List<ZoneStrength> strengthsBeside(char tile, int count, int columns) {
    for (int row = 0; row < count; row++) {
      parts.getMap().setTile(X + columns, Y + row, tile);
    }
    // the center was never computed, so it is no strength here
    return new PlaceStrengths(
            parts.getMap(), new FixedCenter(X, Y), new CityCenterTrust(), parts.getSettings())
        .strengthsAt(X, Y);
  }

  @Test
  void fourTilesOfWaterAreAStrength() {
    assertThat(strengthsBeside(RIVER, 4, 4)).containsExactly(ZoneStrength.WATER_NEARBY);
  }

  @Test
  void threeTilesOfWaterAreNone() {
    assertThat(strengthsBeside(RIVER, 3, 4)).isEmpty();
  }

  @Test
  void waterFiveColumnsAwayIsTooFar() {
    assertThat(strengthsBeside(RIVER, 4, 5)).isEmpty();
  }

  @Test
  void fourTilesOfWoodsAreAStrength() {
    assertThat(strengthsBeside(WOODS, 4, 4)).containsExactly(ZoneStrength.GREEN_NEARBY);
  }

  @Test
  void threeTilesOfWoodsAreNone() {
    assertThat(strengthsBeside(WOODS, 3, 4)).isEmpty();
  }

  @Test
  void woodsFiveColumnsAwayAreTooFar() {
    assertThat(strengthsBeside(WOODS, 4, 5)).isEmpty();
  }

  @Test
  void aFountainCountsAsGreen() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getMap().setTile(X - 1, Y, FOUNTAIN);

    assertThat(strengthsBeside(WOODS, 3, 4)).containsExactly(ZoneStrength.GREEN_NEARBY);
  }

  @Test
  void aFountainDoesNotCountWithItsRuleOff() {
    parts.getSettings().setMode(GameMode.MODERN);
    parts.getSettings().switchRule(CityRule.FOUNTAINS_ARE_GREEN, /* on= */ false);
    parts.getMap().setTile(X - 1, Y, FOUNTAIN);

    assertThat(strengthsBeside(WOODS, 3, 4)).isEmpty();
  }
}

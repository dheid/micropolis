package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.FLOOD;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The rule RUINED_ZONES_REGROW with a flood. */
class RuinedZonesFloodTest {

  private static final int PICTURE = FLOOD + 1;

  private static int shopAfterFlood(boolean rule) {
    return RuinedTown.center(RuinedTown.flooded(new ScriptedDraws(0), CZB, rule));
  }

  @Test
  void leavesAnEmptyShopZone() {
    assertThat(shopAfterFlood(/* rule= */ true)).isEqualTo((int) COMCLR);
  }

  @Test
  void floodsTheShopWithTheRuleOff() {
    assertThat(shopAfterFlood(/* rule= */ false)).isEqualTo(PICTURE);
  }

  @Test
  void sparesAnEmptyShopZone() {
    assertThat(
            RuinedTown.center(RuinedTown.flooded(new ScriptedDraws(0), COMCLR, /* rule= */ true)))
        .isEqualTo((int) COMCLR);
  }

  @ParameterizedTest
  @ValueSource(ints = {CZB, COMCLR})
  void drawsAsTheOriginalWithTheRuleOff(int center) {
    ScriptedDraws draws = new ScriptedDraws(0);
    RuinedTown.flooded(draws, (char) center, /* rule= */ false);

    assertThat(draws.bounds()).isEqualTo(List.of(8, 3, 8, 8, 8));
  }

  @ParameterizedTest
  @ValueSource(ints = {CZB, COMCLR})
  void drawsNoPictureOfWaterThatDoesNotFloodTheCenter(int center) {
    ScriptedDraws draws = new ScriptedDraws(0);
    RuinedTown.flooded(draws, (char) center, /* rule= */ true);

    assertThat(draws.bounds()).isEqualTo(List.of(8, 8, 8, 8));
  }
}

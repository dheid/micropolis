package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.TINYEXP;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import java.util.List;
import micropolisj.foundation.view.SpriteKind;
import micropolisj.gameplay.CityParts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** The rule RUINED_ZONES_REGROW under the feet of a monster or a tornado. */
class RuinedZonesMonsterTest {

  private static CityParts trampled(char center, boolean rule, int steps) {
    CityParts parts = RuinedTown.with(new ScriptedDraws(), center, rule);
    for (int i = 0; i < steps; i++) {
      TramplingMonster.step(parts, RuinedTown.X, RuinedTown.Y);
    }
    return parts;
  }

  private static long explosions(CityParts parts) {
    return Arrays.stream(parts.getSprites().toArray())
        .filter(sprite -> sprite.getKind() == SpriteKind.EXP)
        .count();
  }

  @Test
  void leavesAnEmptyShopZone() {
    assertThat(RuinedTown.center(trampled(CZB, /* rule= */ true, 1))).isEqualTo((int) COMCLR);
  }

  @Test
  void stompsTheShopWithTheRuleOff() {
    assertThat(RuinedTown.center(trampled(CZB, /* rule= */ false, 1))).isEqualTo((int) TINYEXP);
  }

  @ParameterizedTest
  @CsvSource({
    "true, " + (int) CZB + ", 1, 1",
    "true, " + (int) CZB + ", 2, 1",
    "true, " + (int) COMCLR + ", 1, 0",
    "false, " + (int) CZB + ", 1, 1",
    "false, " + (int) COMCLR + ", 1, 1"
  })
  void setsOffExplosionsOnlyForABuilding(boolean rule, int center, int steps, long explosions) {
    assertThat(explosions(trampled((char) center, rule, steps))).isEqualTo(explosions);
  }

  @ParameterizedTest
  @CsvSource({"true", "false"})
  void drawsTheSameNumbersEitherWay(boolean rule) {
    ScriptedDraws draws = new ScriptedDraws();
    TramplingMonster.step(RuinedTown.with(draws, CZB, rule), RuinedTown.X, RuinedTown.Y);

    assertThat(draws.bounds()).isEqualTo(List.of(11));
  }
}

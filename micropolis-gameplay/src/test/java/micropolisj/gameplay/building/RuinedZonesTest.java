package micropolisj.gameplay.building;

import static micropolisj.foundation.map.TileConstants.COMCLR;
import static micropolisj.foundation.map.TileConstants.CZB;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.HOSPITAL;
import static micropolisj.foundation.map.TileConstants.INDCLR;
import static micropolisj.foundation.map.TileConstants.IZB;
import static micropolisj.foundation.map.TileConstants.POLICESTATION;
import static micropolisj.foundation.map.TileConstants.RESCLR;
import static micropolisj.foundation.map.TileConstants.RZB;
import static micropolisj.gameplay.building.RuinedTown.X;
import static micropolisj.gameplay.building.RuinedTown.Y;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.CityParts;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

/** The rule RUINED_ZONES_REGROW: a zone that fire reaches stays zoned. */
class RuinedZonesTest {

  /** The fire burns and picks its northern neighbor. */
  private static final int[] NORTH = {0, 0};

  /** The fire picture with the default draw of one. */
  private static final int PICTURE = FIRE + 1;

  private static CityParts burnt(int center, boolean rule) {
    return RuinedTown.burnt(new ScriptedDraws(NORTH), (char) center, rule);
  }

  @ParameterizedTest
  @CsvSource({
    (int) RZB + ", " + (int) RESCLR,
    (int) HOSPITAL + ", " + (int) RESCLR,
    (int) CZB + ", " + (int) COMCLR,
    (int) IZB + ", " + (int) INDCLR
  })
  void leavesAnEmptyZoneWhereADevelopedOneBurnt(int center, int empty) {
    assertThat(RuinedTown.center(burnt(center, /* rule= */ true))).isEqualTo(empty);
  }

  @ParameterizedTest
  @ValueSource(ints = {RESCLR, COMCLR, INDCLR})
  void sparesTheCenterOfAnEmptyZone(int center) {
    assertThat(RuinedTown.center(burnt(center, /* rule= */ true))).isEqualTo(center);
  }

  @ParameterizedTest
  @ValueSource(ints = {RZB, HOSPITAL, CZB, IZB, RESCLR, COMCLR, INDCLR})
  void burnsTheCenterWithTheRuleOff(int center) {
    assertThat(RuinedTown.center(burnt(center, /* rule= */ false))).isEqualTo(PICTURE);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void burnsAStationEitherWay(boolean rule) {
    assertThat(RuinedTown.center(burnt(POLICESTATION, rule))).isEqualTo(PICTURE);
  }

  @ParameterizedTest
  @ValueSource(ints = {RZB, HOSPITAL, CZB, IZB, RESCLR, COMCLR, INDCLR, POLICESTATION})
  void drawsAsTheOriginalWithTheRuleOff(int center) {
    ScriptedDraws draws = new ScriptedDraws(NORTH);
    RuinedTown.burnt(draws, (char) center, /* rule= */ false);

    assertThat(draws.bounds()).isEqualTo(List.of(4, 8, 4, 8, 8, 8, 11));
  }

  @ParameterizedTest
  @ValueSource(ints = {RZB, IZB, RESCLR, COMCLR, INDCLR})
  void drawsNoPictureOfAFireThatDoesNotBurnTheCenter(int center) {
    ScriptedDraws draws = new ScriptedDraws(NORTH);
    RuinedTown.burnt(draws, (char) center, /* rule= */ true);

    assertThat(draws.bounds()).isEqualTo(List.of(4, 8, 8, 8, 8, 11));
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void blowsUpADevelopedFactoryEitherWay(boolean rule) {
    CityParts parts = RuinedTown.with(new ScriptedDraws(NORTH), (char) (IZB + 9), rule);
    parts.getMap().setTile(X, Y + 1, FIRE);
    new FireSpread(parts).burn(X, Y + 1);

    assertThat(parts.getSprites().toArray()).hasSize(1);
  }
}

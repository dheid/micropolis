package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.api.Test;

/** Which changes of tiles the distribution of the power can see. */
class CityMapPowerChangesTest {
  private final CityParts parts = TownFixture.flatParts(1);
  private final CityMap map = parts.getMap();

  private int changesBy(char before, char after) {
    map.setTile(5, 5, before);
    int counted = map.getPowerChanges();
    map.setTile(5, 5, after);
    return map.getPowerChanges() - counted;
  }

  @Test
  void countsABuiltLine() {
    assertThat(changesBy(TileConstants.DIRT, TileConstants.LHPOWER)).isOne();
  }

  @Test
  void countsACutLine() {
    assertThat(changesBy(TileConstants.LHPOWER, TileConstants.DIRT)).isOne();
  }

  @Test
  void countsAPlantOfAnotherKind() {
    assertThat(changesBy(TileConstants.POWERPLANT, TileConstants.NUCLEAR)).isOne();
  }

  @Test
  void countsAChangeOfTheWholeMap() {
    int counted = map.getPowerChanges();
    parts.getMapEvents().wholeMapChanged();

    assertThat(map.getPowerChanges()).isGreaterThan(counted);
  }

  @Test
  void ignoresARoadBuiltOnDirt() {
    assertThat(changesBy(TileConstants.DIRT, TileConstants.ROADS)).isZero();
  }

  @Test
  void ignoresThePowerOfATile() {
    map.setTile(5, 5, TileConstants.LHPOWER);
    int counted = map.getPowerChanges();
    map.setTilePower(5, 5, /* power= */ true);

    assertThat(map.getPowerChanges()).isEqualTo(counted);
  }
}

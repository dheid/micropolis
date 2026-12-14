package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The number of the text that describes a tile when the player asks what it is. */
class TileDescriptionTest {

  /** A tile number that tiles.rc does not define. */
  private static final int UNKNOWN_TILE = LOMASK;

  /** A tile of the coal power plant left of its center, without attributes of its own. */
  private static final int COAL_PLANT_PART = POWERPLANT - 1;

  /** A river tile without a description of its own. */
  private static final int UNDESCRIBED_TILE = 1;

  @Test
  void numbersTheDescriptionOfATile() {
    assertThat(TileConstants.getDescriptionNumber(FIRE)).isEqualTo(6);
  }

  @Test
  void aBuildingPartTakesTheDescriptionOfItsBuilding() {
    assertThat(TileConstants.getDescriptionNumber(COAL_PLANT_PART)).isEqualTo(15);
  }

  @Test
  void aTileWithoutDescriptionHasNone() {
    assertThat(TileConstants.getDescriptionNumber(UNDESCRIBED_TILE)).isEqualTo(-1);
  }

  @Test
  void anUnknownTileHasNoDescription() {
    assertThat(TileConstants.getDescriptionNumber(UNKNOWN_TILE)).isEqualTo(-1);
  }
}

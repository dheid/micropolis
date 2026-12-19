package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.DIRT;
import static micropolisj.foundation.map.TileConstants.FIRE;
import static micropolisj.foundation.map.TileConstants.LOMASK;
import static micropolisj.foundation.map.TileConstants.POWERPLANT;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** What tiles.rc says about a tile: images, behavior, pollution and size. */
class TileAttributesTest {

  /** A tile number that tiles.rc does not define. */
  private static final int UNKNOWN_TILE = LOMASK;

  /** A tile of the coal power plant left of its center, without attributes of its own. */
  private static final int COAL_PLANT_PART = POWERPLANT - 1;

  @Test
  void namesTheBehaviorOfATile() {
    assertThat(TileConstants.getTileBehavior(FIRE)).isEqualTo("FIRE");
  }

  @Test
  void namesTheImagesOfATile() {
    assertThat(Tiles.require(DIRT).getImages()).containsExactly("terrain@0,0");
  }

  @Test
  void knowsNoBehaviorOfAnUnknownTile() {
    assertThat(TileConstants.getTileBehavior(UNKNOWN_TILE)).isNull();
  }

  @Test
  void aBuildingPartPollutesLikeItsBuilding() {
    assertThat(TileConstants.getPollutionValue(COAL_PLANT_PART)).isEqualTo(100);
  }

  @Test
  void aTilePollutesAsItsOwnValueSays() {
    assertThat(TileConstants.getPollutionValue(FIRE)).isEqualTo(90);
  }

  @Test
  void dirtDoesNotPollute() {
    assertThat(TileConstants.getPollutionValue(DIRT)).isZero();
  }

  @Test
  void anUnknownTileDoesNotPollute() {
    assertThat(TileConstants.getPollutionValue(UNKNOWN_TILE)).isZero();
  }

  @Test
  void aPowerPlantCoversFourByFourTiles() {
    assertThat(TileConstants.getZoneSizeFor(POWERPLANT)).isEqualTo(new CityDimension(4, 4));
  }
}

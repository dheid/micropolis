package micropolisj.foundation.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class TileFramesTest {
  private static final int SMOKING_CHIMNEY = 916;
  private static final int TILE_WITHOUT_IMAGE = 111;
  private static final int CLASSIC_TILES = 960;

  private final TileFrames frames = TileFrames.load();

  @Test
  void readsTheRecipeOnlyOnce() {
    assertThat(TileFrames.load()).isSameAs(frames);
  }

  @Test
  void drawsPowerPlantSmokeOnTopOfTheBuilding() {
    assertThat(frames.layersOf(SMOKING_CHIMNEY))
        .containsExactly(new TileFrame("coal", 32, 0), new TileFrame("coal_smoke_frames", 32, 0));
  }

  @Test
  void drawsTilesWithoutImageAsDirt() {
    assertThat(frames.layersOf(TILE_WITHOUT_IMAGE)).isEqualTo(frames.layersOf(TileConstants.DIRT));
  }

  @Test
  void ignoresTheFlagBitsOfACell() {
    assertThat(frames.layersOf(SMOKING_CHIMNEY | TileConstants.PWRBIT))
        .isEqualTo(frames.layersOf(SMOKING_CHIMNEY));
  }

  @Test
  void wrapsAClassicNumberBeyondTheClassicTiles() {
    assertThat(frames.tileNumber(CLASSIC_TILES + 5)).isEqualTo(5);
  }

  @Test
  void knowsEveryTileOfTheRecipeAndThoseThatOnlyMapsDraw() {
    assertThat(frames.getTileCount()).isEqualTo(TileConstants.LAST_WIDE_TRAFFIC + 1);
  }

  @Test
  void drawsTheEndsOfWoodsFromTheirOwnSheet() {
    assertThat(frames.layersOf(TileConstants.LAST_WOOD_END))
        .containsExactly(new TileFrame("wood_ends", 0, 208));
  }

  @Test
  void leavesTheEndsOfWoodsOutOfTheTilesOfTheSimulation() {
    assertThat(Tiles.get(TileConstants.WOOD_ENDS)).isNull();
  }

  @Test
  void drawsEveryTileFromAtLeastOneLayer() {
    List<Integer> withoutLayers =
        IntStream.range(0, frames.getTileCount())
            .filter(tile -> frames.layersOf(tile).isEmpty())
            .boxed()
            .toList();

    assertThat(withoutLayers).isEmpty();
  }
}

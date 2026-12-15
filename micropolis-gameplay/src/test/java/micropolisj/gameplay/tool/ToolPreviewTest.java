package micropolisj.gameplay.tool;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityRect;
import micropolisj.foundation.map.TileConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ToolPreviewTest {

  /** A preview with the tile 1 at the origin and the tile 2 at (dx, dy). */
  private static ToolPreview previewWithSecondTileAt(int dx, int dy) {
    ToolPreview preview = new ToolPreview();
    preview.setTile(0, 0, 1);
    preview.setTile(dx, dy, 2);
    return preview;
  }

  @ParameterizedTest
  @CsvSource({"2, 0, 0, 0, 3, 1", "-2, 0, -2, 0, 3, 1", "0, 2, 0, 0, 1, 3", "0, -2, 0, -2, 1, 3"})
  void growsInEveryDirection(int dx, int dy, int left, int top, int width, int height) {
    assertThat(previewWithSecondTileAt(dx, dy).getBounds())
        .isEqualTo(new CityRect(left, top, width, height));
  }

  @ParameterizedTest
  @CsvSource({"2, 0", "-2, 0", "0, 2", "0, -2"})
  void keepsTilesWhenGrowingAndClearsTheGap(int dx, int dy) {
    ToolPreview preview = previewWithSecondTileAt(dx, dy);

    assertThat(
            new int[] {
              preview.getTile(0, 0), preview.getTile(dx / 2, dy / 2), preview.getTile(dx, dy)
            })
        .containsExactly(1, TileConstants.CLEAR, 2);
  }
}

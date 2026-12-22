package micropolisj.presentation.client.maplook;

/** The picture of the flow lines of a small map, read pixel by pixel. */
final class FlowPixels {
  private final int[] pixels;

  FlowPixels(RoadMap map, int density) {
    pixels = FlowMap.pixels(map, new RowDensity().row(5, density).row(4, density).row(6, density));
  }

  int size() {
    return pixels.length;
  }

  /** The pixel with what the dashes of the tile look like. */
  int look(int x, int y) {
    return pixels[(y * RoadMap.SIZE + x) * FlowMap.PIXELS_PER_TILE];
  }

  /** The pixel with the axes the dashes of the tile run along. */
  int axes(int x, int y) {
    return pixels[(y * RoadMap.SIZE + x) * FlowMap.PIXELS_PER_TILE + 1];
  }
}

package micropolisj.presentation.client.photo;

import lombok.AllArgsConstructor;

/** A map of tiles of which 40 by 30 show, which draws the same bytes always. */
@AllArgsConstructor
final class FixedSource implements PhotoSource {
  static final byte[] DRAWN = {1, 2, 3};
  static final int BAND = 40;
  private final PhotoArea whole;

  /** A map of 120 by 100 tiles. */
  static FixedSource standard() {
    return new FixedSource(new PhotoArea(0, 0, 120, 100));
  }

  @Override
  public PhotoArea wholeMap() {
    return whole;
  }

  @Override
  public PhotoArea visibleTiles() {
    return new PhotoArea(10, 20, 40, 30);
  }

  @Override
  public int bandHeight(String caption, PhotoFrame frame) {
    return BAND * frame.scale().getFactor();
  }

  @Override
  public byte[] picture(PhotoFrame frame) {
    return DRAWN.clone();
  }
}

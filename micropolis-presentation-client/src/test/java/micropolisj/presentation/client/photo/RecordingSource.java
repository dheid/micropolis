package micropolisj.presentation.client.photo;

import lombok.Getter;

/** The standard map, which keeps the frame it drew last. */
final class RecordingSource implements PhotoSource {
  private final PhotoSource map = FixedSource.standard();

  @Getter
  private PhotoFrame drawn = new PhotoFrame(map.wholeMap(), PhotoScale.ONE, /* withChalk= */ false);

  @Override
  public PhotoArea wholeMap() {
    return map.wholeMap();
  }

  @Override
  public PhotoArea visibleTiles() {
    return map.visibleTiles();
  }

  @Override
  public int bandHeight(String caption, PhotoFrame frame) {
    return map.bandHeight(caption, frame);
  }

  @Override
  public byte[] picture(PhotoFrame frame) {
    drawn = frame;
    return map.picture(frame);
  }
}

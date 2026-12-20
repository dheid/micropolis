package micropolisj.presentation.client.maplook;

/** Receives the pixels of a picture. */
@FunctionalInterface
public interface PixelSink {

  /** A rectangle in classic pixels of the map, 16 to a tile. */
  void rect(int left, int top, int width, int height, int argb);
}

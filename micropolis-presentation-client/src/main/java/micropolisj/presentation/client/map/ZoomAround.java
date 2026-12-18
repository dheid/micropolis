package micropolisj.presentation.client.map;

/** Zooms one level in (positive) or out (negative) around a pixel of the view. */
@FunctionalInterface
public interface ZoomAround {
  void step(int direction, int aroundX, int aroundY);
}

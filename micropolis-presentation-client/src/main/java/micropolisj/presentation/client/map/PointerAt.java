package micropolisj.presentation.client.map;

/**
 * Where the pointer is on the view of the map, in pixels, and whether Ctrl is held, which asks for
 * a straight line, and whether Shift is held, which asks for the bulldozer.
 */
public record PointerAt(int x, int y, boolean control, boolean shift) {

  /** A position where Shift is not held. */
  public PointerAt(int x, int y, boolean control) {
    this(x, y, control, /* shift= */ false);
  }
}

package micropolisj.presentation.client.ambience;

/** From how far away a single sound is heard. */
enum Reach {
  /** A small sound of a single place, which rewards looking closely. */
  CLOSE_UP,
  /** A loud one, such as a horn, which carries over a whole district. */
  DISTRICT;

  boolean includes(ZoomRange zoom) {
    return switch (this) {
      case CLOSE_UP -> zoom == ZoomRange.NEAR;
      case DISTRICT -> zoom != ZoomRange.FAR;
    };
  }
}

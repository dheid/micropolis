package micropolisj.presentation.client.minimap;

/**
 * Which levels of a legend are hatched with diagonal lines, so that they differ without their
 * color: always the worse half, which is the falls of the land value and the rises of crime and
 * pollution.
 */
public enum MiniMapHatching {
  /** No level is hatched. */
  NONE,
  /** The levels from the start of the legend, the lower half of the levels. */
  FIRST_HALF,
  /** The levels up to the end of the legend, the upper half of the levels. */
  SECOND_HALF;

  /** Whether the level with the index {@code level} of {@code levels} levels is hatched. */
  public boolean covers(int level, int levels) {
    return switch (this) {
      case NONE -> false;
      case FIRST_HALF -> level < levels / 2;
      case SECOND_HALF -> level >= levels - levels / 2;
    };
  }
}

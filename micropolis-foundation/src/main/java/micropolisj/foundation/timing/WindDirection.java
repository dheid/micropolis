package micropolisj.foundation.timing;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;

/** The direction the wind blows to, as a step of one tile on the map. */
@Getter
@Accessors(fluent = true)
@RequiredArgsConstructor
public enum WindDirection {
  NORTH(0, -1),
  EAST(1, 0),
  SOUTH(0, 1),
  WEST(-1, 0);

  private final int dx;

  /** Rows are counted downwards, so north is negative. */
  private final int dy;
}

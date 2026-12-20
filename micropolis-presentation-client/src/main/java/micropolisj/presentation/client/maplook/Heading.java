package micropolisj.presentation.client.maplook;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** The direction a car drives in on the map, north being up. */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum Heading {
  NORTH(0, -1, 1),
  EAST(1, 0, 2),
  SOUTH(0, 1, 4),
  WEST(-1, 0, 8);

  private final int dx;
  private final int dy;

  /** The bit of this direction in a set of ways. */
  private final int bit;

  Heading opposite() {
    return switch (this) {
      case NORTH -> SOUTH;
      case EAST -> WEST;
      case SOUTH -> NORTH;
      case WEST -> EAST;
    };
  }
}

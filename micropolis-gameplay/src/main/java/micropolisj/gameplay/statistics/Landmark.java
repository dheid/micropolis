package micropolisj.gameplay.statistics;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.map.LandmarkTiles;

/**
 * The decorations of the modern mode, one for each city class, in the order in which a city earns
 * them.
 */
@Getter
@RequiredArgsConstructor
public enum Landmark {
  FOUNDERS_STATUE(LandmarkTiles.FOUNDERS_STATUE, ChronicleEvent.TOWN),
  GRAND_FOUNTAIN(LandmarkTiles.GRAND_FOUNTAIN, ChronicleEvent.CITY),
  CLOCK_TOWER(LandmarkTiles.CLOCK_TOWER, ChronicleEvent.CAPITAL),
  TRIUMPHAL_ARCH(LandmarkTiles.TRIUMPHAL_ARCH, ChronicleEvent.METROPOLIS),
  GOLDEN_OBELISK(LandmarkTiles.GOLDEN_OBELISK, ChronicleEvent.MEGALOPOLIS);

  private final char tile;

  /** The moment of the chronicle that earns the landmark. */
  private final ChronicleEvent milestone;
}

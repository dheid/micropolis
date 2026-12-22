package micropolisj.presentation.client.tool;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/** What the map marks while the tool of a station is in hand. */
@RequiredArgsConstructor
public enum ReachKind {
  /** The road tiles a police or fire station would reach. */
  ROADS("map.reach"),
  /** The centers of the zones a train station would serve on foot. */
  ZONES("map.served");

  /** The key of the text that tells how many there are. */
  @Getter private final String textKey;
}

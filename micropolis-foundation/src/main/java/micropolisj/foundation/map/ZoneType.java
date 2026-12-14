package micropolisj.foundation.map;

import static micropolisj.foundation.map.TileConstants.COMBASE;
import static micropolisj.foundation.map.TileConstants.LHTHR;
import static micropolisj.foundation.map.TileConstants.NUCLEAR;
import static micropolisj.foundation.map.TileConstants.PORT;

import lombok.RequiredArgsConstructor;

/** The three main types of zones found in Micropolis. */
@RequiredArgsConstructor
public enum ZoneType {
  RESIDENTIAL(COMBASE, NUCLEAR),
  COMMERCIAL(LHTHR, PORT),
  INDUSTRIAL(LHTHR, COMBASE);

  private final int firstDestinationTile;
  private final int lastDestinationTile;

  /** Whether traffic that starts in a zone of this type has arrived when it reaches the tile. */
  public boolean isDestination(int tile) {
    return tile >= firstDestinationTile && tile <= lastDestinationTile;
  }
}

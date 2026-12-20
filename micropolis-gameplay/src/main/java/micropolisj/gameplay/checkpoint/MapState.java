package micropolisj.gameplay.checkpoint;

import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.CityMap;
import micropolisj.gameplay.persistence.MapSanitizer;
import micropolisj.gameplay.state.Checkpointed;
import micropolisj.gameplay.state.StateCursor;

/** The tiles with all their bits. */
@RequiredArgsConstructor
final class MapState implements Checkpointed {

  private final CityMap map;

  @Override
  public void sync(StateCursor state) {
    for (char[] row : map.getTiles()) {
      for (int x = 0; x < row.length; x++) {
        row[x] = (char) state.sync(row[x]);
      }
    }
    if (state.isReading()) {
      MapSanitizer.sanitize(map.getTiles());
    }
  }
}

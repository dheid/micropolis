package micropolisj.presentation.client.map;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** A mover that only notes what it was asked to do, and names the size a glide would end at. */
final class RecordingViewMover implements ViewMover {
  @Getter private final List<String> calls = new ArrayList<>();
  @Setter private int targetTileSize;

  @Override
  public void zoomTo(int size, int aroundX, int aroundY) {
    calls.add("zoom " + size + " " + aroundX + " " + aroundY);
  }

  @Override
  public void scrollBy(int dx, int dy) {
    calls.add("scroll " + dx + " " + dy);
  }

  @Override
  public int getTargetTileSize() {
    return targetTileSize;
  }
}

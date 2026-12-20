package micropolisj.gameplay.checkpoint;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Counts how often the whole map is said to have changed. */
@RequiredArgsConstructor
final class WholeMapCounter implements MapListener {

  private final AtomicInteger count;

  @Override
  public void wholeMapChanged() {
    count.incrementAndGet();
  }

  @Override
  public void mapOverlayDataChanged() {
    // only the whole map counts
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    // only the whole map counts
  }

  @Override
  public void tilesAnimated() {
    // only the whole map counts
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    // only the whole map counts
  }
}

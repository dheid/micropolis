package micropolisj.gameplay;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

@Getter(AccessLevel.PACKAGE)
final class CountingMapListener implements MapListener {
  private final AtomicInteger tileChanges = new AtomicInteger();
  private final AtomicInteger wholeMapChanges = new AtomicInteger();

  @Override
  public void mapOverlayDataChanged() {
    // nothing to do
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    // nothing to do
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    tileChanges.incrementAndGet();
  }

  @Override
  public void tilesAnimated() {
    // nothing to do
  }

  @Override
  public void wholeMapChanged() {
    wholeMapChanges.incrementAndGet();
  }
}

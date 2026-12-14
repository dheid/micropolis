package micropolisj.engine;

import java.util.concurrent.atomic.AtomicInteger;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.engine.view.MapListener;
import micropolisj.engine.view.SpriteView;

@Getter(AccessLevel.PACKAGE)
final class CountingMapListener implements MapListener {
  private final AtomicInteger tileChanges = new AtomicInteger();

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
  public void wholeMapChanged() {
    // nothing to do
  }
}

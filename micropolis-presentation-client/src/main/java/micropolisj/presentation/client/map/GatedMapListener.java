package micropolisj.presentation.client.map;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/**
 * Passes everything on to {@code listener}, the next images only while {@code animated} and only
 * every {@code interval}-th one. It counts for its listener alone, so that every map shows the same
 * share of them.
 */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class GatedMapListener implements MapListener {
  private final MapListener listener;
  private final BooleanSupplier animated;
  private final IntSupplier interval;
  private int skipped;

  @Override
  public void mapOverlayDataChanged() {
    listener.mapOverlayDataChanged();
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    listener.spriteMoved(sprite);
  }

  @Override
  public void tilesAnimated() {
    if (animated.getAsBoolean() && isDue()) {
      listener.tilesAnimated();
    }
  }

  private boolean isDue() {
    skipped++;
    if (skipped < interval.getAsInt()) {
      return false;
    }
    skipped = 0;
    return true;
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    listener.tileChanged(xpos, ypos);
  }

  @Override
  public void wholeMapChanged() {
    listener.wholeMapChanged();
  }
}

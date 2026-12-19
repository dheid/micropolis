package micropolisj.presentation.client.map;

import java.util.function.BooleanSupplier;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Passes everything on to {@code listener}, the next images only while {@code animated}. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class GatedMapListener implements MapListener {
  private final MapListener listener;
  private final BooleanSupplier animated;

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
    if (animated.getAsBoolean()) {
      listener.tilesAnimated();
    }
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

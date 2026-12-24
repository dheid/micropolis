package micropolisj.presentation.client.minimap;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Tells apart the changes of a map that matter to its districts. */
@RequiredArgsConstructor
final class DistrictChangeListener implements MapListener {
  private final Runnable onTile;
  private final Runnable onReport;
  private final Runnable onReplaced;

  @Override
  public void tileChanged(int xpos, int ypos) {
    onTile.run();
  }

  @Override
  public void mapOverlayDataChanged() {
    onReport.run();
  }

  @Override
  public void wholeMapChanged() {
    onReplaced.run();
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    // districts have no sprites
  }

  @Override
  public void tilesAnimated() {
    // a loop of pictures moves no border
  }
}

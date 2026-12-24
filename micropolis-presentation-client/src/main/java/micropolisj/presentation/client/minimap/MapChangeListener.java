package micropolisj.presentation.client.minimap;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Tells apart the changes of a map that matter to what is searched in its tiles. */
@RequiredArgsConstructor
final class MapChangeListener implements MapListener {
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
    // sprites are no tiles
  }

  @Override
  public void tilesAnimated() {
    // a loop of pictures changes nothing on the map
  }
}

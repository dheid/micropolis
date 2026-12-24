package micropolisj.presentation.client.minimap;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Runs an action when the city replaced its whole map, as after loading or a jump in time. */
@RequiredArgsConstructor
final class WholeMapListener implements MapListener {
  private final Runnable onReplaced;

  @Override
  public void wholeMapChanged() {
    onReplaced.run();
  }

  @Override
  public void mapOverlayDataChanged() {
    // a front end redraws from the city's own events
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    // the small map shows no sprites
  }

  @Override
  public void tilesAnimated() {
    // a front end redraws from the city's own events
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    // a front end redraws from the city's own events
  }
}

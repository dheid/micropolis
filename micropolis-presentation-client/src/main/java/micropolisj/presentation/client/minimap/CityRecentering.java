package micropolisj.presentation.client.minimap;

import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Moves the view to the center of a city that replaced its whole map. */
@RequiredArgsConstructor
final class CityRecentering implements MapListener {
  private final Runnable recenter;

  @Override
  public void wholeMapChanged() {
    recenter.run();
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

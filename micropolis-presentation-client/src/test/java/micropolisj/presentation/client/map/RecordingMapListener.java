package micropolisj.presentation.client.map;

import java.util.List;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.foundation.view.MapListener;
import micropolisj.foundation.view.SpriteView;

/** Notes what a map tells. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
final class RecordingMapListener implements MapListener {
  private final List<String> heard;

  @Override
  public void mapOverlayDataChanged() {
    heard.add("overlay");
  }

  @Override
  public void spriteMoved(SpriteView sprite) {
    heard.add("sprite");
  }

  @Override
  public void tilesAnimated() {
    heard.add("animated");
  }

  @Override
  public void tileChanged(int xpos, int ypos) {
    heard.add("tile " + xpos + " " + ypos);
  }

  @Override
  public void wholeMapChanged() {
    heard.add("whole");
  }
}

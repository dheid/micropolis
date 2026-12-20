package micropolisj.presentation.client.menu;

import lombok.Getter;
import micropolisj.foundation.view.MapSource;
import micropolisj.presentation.client.layout.WindowViews;
import micropolisj.presentation.client.minimap.FakeViewport;

/** What the window of a game without windows shows beside its map. */
@Getter
final class ShownWindow {
  private final FakeViewport viewport = new FakeViewport();
  private final WindowViews views;

  ShownWindow(MapSource city) {
    views = new WindowViews(city, viewport);
  }
}

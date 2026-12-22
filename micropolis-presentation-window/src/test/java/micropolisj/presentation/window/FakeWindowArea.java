package micropolisj.presentation.window;

import lombok.Getter;
import micropolisj.presentation.client.setting.ScreenArea;
import micropolisj.presentation.compose.window.WindowArea;
import org.jspecify.annotations.NullMarked;

/** The place of a window that shows nowhere. */
@NullMarked
class FakeWindowArea implements WindowArea {
  private ScreenArea area = new ScreenArea(0, 0, 0, 0);
  @Getter private boolean maximized;

  @Override
  public void placeAt(ScreenArea opening) {
    area = opening;
  }

  @Override
  public void maximize() {
    maximized = true;
  }

  @Override
  public ScreenArea bounds() {
    return area;
  }
}

package micropolisj.presentation.client.pie;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.experimental.Accessors;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.map.MapView;

/** A pie menu on a map 800 x 600 pixels large that records the chosen tools. */
@Getter
@Accessors(fluent = true)
final class PieMenuFixture {
  private final FakeScheduler scheduler = new FakeScheduler();
  private final List<MicropolisTool> chosen = new ArrayList<>();
  private final PieMenu menu;

  PieMenuFixture() {
    MapView map = new MapView(120, 100, 16);
    map.resize(800, 600);
    menu = new PieMenu(map, scheduler, () -> true, tool -> true, chosen::add);
  }

  /** Presses and releases at one spot, then clicks towards ({@code dx}, {@code dy}). */
  void clickTwice(int dx, int dy) {
    click(400, 300);
    click(400 + dx, 300 + dy);
  }

  void click(int x, int y) {
    menu.press(x, y);
    menu.release(x, y);
  }

  void stroke(int fromX, int fromY, int toX, int toY) {
    menu.press(fromX, fromY);
    menu.move(toX, toY);
    menu.release(toX, toY);
  }
}

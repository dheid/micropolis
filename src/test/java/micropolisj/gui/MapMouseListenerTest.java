package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapMouseListenerTest {

  @Test
  void zoomsInWhenTheWheelTurnsUp() {
    GameFixture game = new GameFixture();
    List<Integer> directions = new ArrayList<>();
    MapMouseListener listener =
        new MapMouseListener(
            new ToolController(game.map, () -> game.city, null),
            game.map,
            (direction, point) -> directions.add(direction),
            new ErrorReporter(game.prompts, () -> {}));

    listener.mouseWheelMoved(
        new MouseWheelEvent(
            game.map, MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 1, 1, 0, false, 0, 1, -1));

    assertThat(directions).containsExactly(1);
  }
}

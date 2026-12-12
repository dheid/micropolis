package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import micropolisj.engine.event.MicropolisMessage;
import micropolisj.engine.event.Sound;
import micropolisj.engine.map.CityLocation;
import micropolisj.gui.prompt.ErrorReporter;
import org.junit.jupiter.api.Test;

class MapMouseListenerTest {

  @Test
  void zoomsInWhenTheWheelTurnsUp() {
    GameFixture game = new GameFixture();
    List<Integer> directions = new ArrayList<>();
    MapMouseListener listener =
        new MapMouseListener(
            new ToolController(game.map, () -> game.city, new SilentEffects()),
            game.map,
            (direction, point) -> directions.add(direction),
            new ErrorReporter(game.prompts, () -> {}));

    listener.mouseWheelMoved(
        new MouseWheelEvent(
            game.map, MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 1, 1, 0, false, 0, 1, -1));

    assertThat(directions).containsExactly(1);
  }

  private static final class SilentEffects implements ToolController.Effects {
    @Override
    public boolean confirmDemolition() {
      return true;
    }

    @Override
    public void queried(int x, int y) {
      // nothing to do
    }

    @Override
    public void built() {
      // nothing to do
    }

    @Override
    public void message(MicropolisMessage message) {
      // nothing to do
    }

    @Override
    public void sound(Sound sound, CityLocation location) {
      // nothing to do
    }
  }
}

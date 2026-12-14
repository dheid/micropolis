package micropolisj.gui;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JScrollPane;
import micropolisj.engine.tool.MicropolisTool;
import micropolisj.gui.prompt.ErrorReporter;
import org.junit.jupiter.api.Test;

class MapMouseListenerTest {

  @Test
  void handsTheWheelOn() {
    GameFixture game = new GameFixture();
    List<Integer> rotations = new ArrayList<>();
    MapMouseListener listener =
        new MapMouseListener(
            new ToolController(game.getMap(), game::city, new SilentEffects()),
            new DragPanner(new JScrollPane(game.getMap()), () -> false),
            game.getMap(),
            event -> rotations.add(event.getWheelRotation()),
            new ErrorReporter(game.getPrompts(), () -> {}));

    listener.mouseWheelMoved(
        new MouseWheelEvent(
            game.getMap(), MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 1, 1, 0, false, 0, 1, -1));

    assertThat(rotations).containsExactly(-1);
  }

  @Test
  void buildsWhereTheSelectedToolIsClicked() {
    GameFixture game = new GameFixture();
    game.city().getBudget().setTotalFunds(1_000);
    ToolController tools = new ToolController(game.getMap(), game::city, new SilentEffects());
    tools.setTool(MicropolisTool.PARK);
    MapMouseListener listener =
        new MapMouseListener(
            tools,
            new DragPanner(new JScrollPane(game.getMap()), () -> false),
            game.getMap(),
            event -> {},
            new ErrorReporter(game.getPrompts(), () -> {}));

    listener.mousePressed(click(game, MouseEvent.MOUSE_PRESSED));
    listener.mouseDragged(click(game, MouseEvent.MOUSE_DRAGGED));
    listener.mouseReleased(click(game, MouseEvent.MOUSE_RELEASED));
    listener.mouseMoved(click(game, MouseEvent.MOUSE_MOVED));
    listener.mouseExited(click(game, MouseEvent.MOUSE_EXITED));

    assertThat(game.city().getBudget().getTotalFunds()).isLessThan(1_000);
  }

  @Test
  void buildsNothingWhileSpaceDragsTheMap() {
    GameFixture game = new GameFixture();
    game.city().getBudget().setTotalFunds(1_000);
    ToolController tools = new ToolController(game.getMap(), game::city, new SilentEffects());
    tools.setTool(MicropolisTool.PARK);
    MapMouseListener listener =
        new MapMouseListener(
            tools,
            new DragPanner(new JScrollPane(game.getMap()), () -> true),
            game.getMap(),
            event -> {},
            new ErrorReporter(game.getPrompts(), () -> {}));

    listener.mousePressed(click(game, MouseEvent.MOUSE_PRESSED));
    listener.mouseDragged(click(game, MouseEvent.MOUSE_DRAGGED));
    listener.mouseReleased(click(game, MouseEvent.MOUSE_RELEASED));

    assertThat(game.city().getBudget().getTotalFunds()).isEqualTo(1_000);
  }

  private static MouseEvent click(GameFixture game, int type) {
    return new MouseEvent(game.getMap(), type, 0L, 0, 8, 8, 1, false, MouseEvent.BUTTON1);
  }
}

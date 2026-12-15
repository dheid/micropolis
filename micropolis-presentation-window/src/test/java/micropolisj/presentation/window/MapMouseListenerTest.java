package micropolisj.presentation.window;

import static org.assertj.core.api.Assertions.assertThat;

import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.swing.JScrollPane;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.prompt.ErrorReporter;
import micropolisj.presentation.client.tool.ToolController;
import micropolisj.presentation.client.tool.ToolOutcome;
import micropolisj.presentation.views.input.MapCursor;
import org.junit.jupiter.api.Test;

class MapMouseListenerTest {

  /** The listener of a game, with the panning answering as the supplier says. */
  private static MapMouseListener listener(
      GameFixture game,
      ToolController tools,
      BooleanSupplier panning,
      Consumer<MouseWheelEvent> wheel) {
    return new MapMouseListener(
        new MouseStrokes(game.getMap(), tools),
        new MapCursor(game.getMap(), tools),
        new DragPanner(new JScrollPane(game.getMap()), panning),
        game.getMap(),
        wheel,
        new ErrorReporter(game.getPrompts(), () -> {}));
  }

  private static boolean dragging() {
    return true;
  }

  private static boolean notDragging() {
    return false;
  }

  private static ToolController parkTool(GameFixture game) {
    ToolController tools =
        new ToolController(
            new DrawingAreaToolView(game.getMap()),
            () -> game.city().getToolTarget(),
            new ToolOutcome(
                () -> game.city().getToolTarget(),
                () -> game.city().getCityMap(),
                new SilentEffects()));
    tools.setTool(MicropolisTool.PARK);
    return tools;
  }

  @Test
  void handsTheWheelOn() {
    GameFixture game = new GameFixture();
    List<Integer> rotations = new ArrayList<>();
    MapMouseListener listener =
        listener(
            game,
            new ToolController(
                new DrawingAreaToolView(game.getMap()),
                () -> game.city().getToolTarget(),
                new ToolOutcome(
                    () -> game.city().getToolTarget(),
                    () -> game.city().getCityMap(),
                    new SilentEffects())),
            MapMouseListenerTest::notDragging,
            event -> rotations.add(event.getWheelRotation()));

    listener.mouseWheelMoved(
        new MouseWheelEvent(
            game.getMap(), MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 1, 1, 0, false, 0, 1, -1));

    assertThat(rotations).containsExactly(-1);
  }

  @Test
  void buildsWhereTheSelectedToolIsClicked() {
    GameFixture game = new GameFixture();
    game.city().getBudget().setTotalFunds(1_000);
    MapMouseListener listener =
        listener(game, parkTool(game), MapMouseListenerTest::notDragging, event -> {});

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
    MapMouseListener listener =
        listener(game, parkTool(game), MapMouseListenerTest::dragging, event -> {});

    listener.mousePressed(click(game, MouseEvent.MOUSE_PRESSED));
    listener.mouseDragged(click(game, MouseEvent.MOUSE_DRAGGED));
    listener.mouseReleased(click(game, MouseEvent.MOUSE_RELEASED));

    assertThat(game.city().getBudget().getTotalFunds()).isEqualTo(1_000);
  }

  private static MouseEvent click(GameFixture game, int type) {
    return new MouseEvent(game.getMap(), type, 0L, 0, 8, 8, 1, false, MouseEvent.BUTTON1);
  }
}

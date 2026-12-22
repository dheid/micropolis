package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.List;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.tool.MicropolisTool;
import micropolisj.presentation.client.chalk.ChalkLine;
import micropolisj.presentation.client.chalk.ChalkPoint;
import micropolisj.presentation.client.pie.PieMenu;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MapPointerChalkTest {
  private static final boolean PLAIN = false;
  // tiles of 32 pixels, so that a pixel of the view is half a unit of chalk
  private final MapView view = MapViews.sized(120, 100, 32, 200, 200);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final MapCursor cursor = new MapCursor(view, tools);
  private final PieMenu pie =
      new PieMenu(view, new FakeScheduler(), () -> false, tool -> true, tool -> {});
  private final MapPointer pointer =
      new MapPointer(view, tools, cursor, new DragPan(view, () -> false), () -> {}, pie);

  @BeforeEach
  void takeTheChalk() {
    tools.getPen().take(MicropolisTool.CHALK);
  }

  private void drag() {
    pointer.press(PointerButton.PRIMARY, new PointerAt(10, 20, PLAIN));
    pointer.drag(EnumSet.of(PointerButton.PRIMARY), new PointerAt(74, 20, PLAIN));
  }

  @Test
  void drawsThroughTheExactPlacesOfThePointer() {
    drag();

    assertThat(tools.getChalk().lines())
        .containsExactly(new ChalkLine(List.of(new ChalkPoint(5, 10), new ChalkPoint(37, 10))));
  }

  @Test
  void showsTheCursorOfTheToolWhileDrawing() {
    drag();

    assertThat(tools.getCalls()).containsExactly("show 0,0", "show 2,0");
  }

  @Test
  void finishesTheStrokeOnRelease() {
    drag();

    pointer.release(PointerButton.PRIMARY, new PointerAt(74, 20, PLAIN));

    assertThat(tools.getCalls()).endsWith("finish");
  }

  @Test
  void stillQueriesWithTheSecondaryButton() {
    pointer.press(PointerButton.SECONDARY, new PointerAt(10, 20, PLAIN));

    assertThat(tools.getCalls()).containsExactly("query 0,0");
  }
}

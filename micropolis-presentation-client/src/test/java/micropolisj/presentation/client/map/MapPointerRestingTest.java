package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.presentation.client.pie.PieMenu;
import org.junit.jupiter.api.Test;

/** A front end may report a pointer that only rests again; the keys keep their cursor then. */
class MapPointerRestingTest {
  private static final String SHOWN_2_3 = "show 2,3";
  private static final PointerAt TILE_2_3 = new PointerAt(40, 56, /* control= */ false);
  private static final PointerAt TILE_7_3 = new PointerAt(120, 56, /* control= */ false);

  private final MapView view = MapViews.sized(120, 100, 16, 200, 200);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final MapCursor cursor = new MapCursor(view, tools);
  private final PieMenu pie =
      new PieMenu(view, new FakeScheduler(), () -> false, tool -> true, tool -> {});
  private final MapPointer pointer =
      new MapPointer(view, tools, cursor, new DragPan(view, () -> false), () -> {}, pie);

  @Test
  void beginsTheStrokeWhereTheKeysPutTheCursorWhileThePointerRests() {
    pointer.move(TILE_2_3);
    cursor.move(1, 0);
    pointer.move(TILE_2_3);

    cursor.apply();

    assertThat(tools.getCalls()).containsExactly(SHOWN_2_3, "show 3,3", "begin 3,3");
  }

  @Test
  void drawsOnFromTheKeyboardCursorWhileThePointerRests() {
    pointer.move(TILE_2_3);
    cursor.apply();
    tools.setDrawing(true);
    cursor.move(0, 1);
    pointer.move(TILE_2_3);

    cursor.move(0, 1);

    assertThat(tools.getCalls()).containsExactly(SHOWN_2_3, "begin 2,3", "draw 2,4", "draw 2,5");
  }

  @Test
  void keepsTheKeyboardCursorWhilePointerRestsWhereItClicked() {
    pointer.press(PointerButton.PRIMARY, TILE_2_3);
    pointer.release(PointerButton.PRIMARY, TILE_2_3);
    cursor.move(1, 0);

    pointer.move(TILE_2_3);

    assertThat(tools.getCalls()).containsExactly("begin 2,3", "finish", "show 3,3");
  }

  @Test
  void followsThePointerAgainOnceItReallyMoves() {
    pointer.move(TILE_2_3);
    cursor.move(1, 0);

    pointer.move(TILE_7_3);
    cursor.move(1, 0);

    assertThat(tools.getCalls()).containsExactly(SHOWN_2_3, "show 3,3", "show 7,3", "show 8,3");
  }

  @Test
  void showsTheTileThatScrolledUnderARestingPointerWhileNoKeyMovedTheCursor() {
    pointer.move(TILE_2_3);
    view.scrollTo(160, 0);

    pointer.move(TILE_2_3);

    assertThat(tools.getCalls()).containsExactly(SHOWN_2_3, "show 12,3");
  }
}

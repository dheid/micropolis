package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.presentation.client.pie.PieMenu;
import org.junit.jupiter.api.Test;

class MapPointerBulldozeTest {
  private static final boolean NO_CONTROL = false;
  private static final boolean SHIFT = true;
  private static final boolean NO_SHIFT = false;

  private final MapView view = MapViews.sized(120, 100, 16, 200, 200);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final PieMenu pie =
      new PieMenu(view, new FakeScheduler(), () -> false, tool -> true, tool -> {});
  private final MapPointer pointer =
      new MapPointer(
          view, tools, new MapCursor(view, tools), new DragPan(view, () -> false), () -> {}, pie);

  @Test
  void bulldozesWhileShiftIsHeld() {
    pointer.press(PointerButton.PRIMARY, new PointerAt(40, 56, NO_CONTROL, SHIFT));

    assertThat(tools.getCalls()).containsExactly("bulldoze", "begin 2,3");
  }

  @Test
  void usesTheSelectedToolWithoutShift() {
    pointer.press(PointerButton.PRIMARY, new PointerAt(40, 56, NO_CONTROL, NO_SHIFT));

    assertThat(tools.getCalls()).containsExactly("begin 2,3");
  }
}

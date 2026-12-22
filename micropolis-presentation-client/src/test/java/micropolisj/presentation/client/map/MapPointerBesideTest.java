package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.presentation.client.pie.PieMenu;
import org.junit.jupiter.api.Test;

/** A map of 4 by 4 tiles in a larger view, which shows space beside the map. */
class MapPointerBesideTest {
  private static final PointerAt BESIDE = new PointerAt(100, 10, /* control= */ false);

  private final MapView view = MapViews.sized(4, 4, 16, 200, 200);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private boolean cursorHidden;
  private final MapPointer pointer =
      new MapPointer(
          view,
          tools,
          new MapCursor(view, tools),
          new DragPan(view, () -> false),
          () -> cursorHidden = true,
          new PieMenu(view, new FakeScheduler(), () -> false, tool -> true, tool -> {}));

  @Test
  void usesNoToolBesideTheMap() {
    pointer.press(PointerButton.PRIMARY, BESIDE);

    assertThat(tools.getCalls()).isEmpty();
  }

  @Test
  void hidesTheCursorBesideTheMap() {
    pointer.move(BESIDE);

    assertThat(cursorHidden).isTrue();
  }
}

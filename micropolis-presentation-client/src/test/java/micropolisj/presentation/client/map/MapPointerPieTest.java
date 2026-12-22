package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.presentation.client.pie.PieMenu;
import org.junit.jupiter.api.Test;

/** The mouse on the map while the pie menu is switched on. */
class MapPointerPieTest {
  private static final PointerAt TILE_2_3 = new PointerAt(40, 56, /* control= */ false);

  private final MapView view = MapViews.sized(120, 100, 16, 200, 200);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final PieMenu pie =
      new PieMenu(view, new FakeScheduler(), () -> true, tool -> true, tool -> {});
  private final MapPointer pointer =
      new MapPointer(
          view, tools, new MapCursor(view, tools), new DragPan(view, () -> false), () -> {}, pie);

  @Test
  void asksNothingWithTheSecondaryButton() {
    pointer.press(PointerButton.SECONDARY, TILE_2_3);

    assertThat(tools.getCalls()).isEmpty();
  }

  @Test
  void opensThePieMenuWithTheSecondaryButton() {
    pointer.press(PointerButton.SECONDARY, TILE_2_3);

    assertThat(pie.view()).isPresent();
  }

  @Test
  void drawsNothingWithThePrimaryButtonWhileTheMenuIsOpen() {
    pointer.press(PointerButton.SECONDARY, TILE_2_3);
    pointer.release(PointerButton.SECONDARY, TILE_2_3);
    pointer.press(PointerButton.PRIMARY, TILE_2_3);

    assertThat(tools.getCalls()).isEmpty();
  }

  @Test
  void closesTheMenuWithTheMiddleButton() {
    pointer.press(PointerButton.SECONDARY, TILE_2_3);
    pointer.press(PointerButton.MIDDLE, TILE_2_3);

    assertThat(pie.view()).isEmpty();
  }
}

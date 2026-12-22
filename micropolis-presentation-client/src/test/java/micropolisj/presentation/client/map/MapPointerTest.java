package micropolisj.presentation.client.map;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.presentation.client.pie.PieMenu;
import org.junit.jupiter.api.Test;

class MapPointerTest {
  private static final boolean PLAIN = false;
  private static final boolean CONTROL = true;
  private static final PointerAt TILE_2_3 = new PointerAt(40, 56, PLAIN);

  private final MapView view = MapViews.sized(120, 100, 16, 200, 200);
  private final RecordingCursorTools tools = new RecordingCursorTools();
  private final MapCursor cursor = new MapCursor(view, tools);
  private boolean spaceHeld;
  private boolean cursorHidden;
  private final PieMenu pie =
      new PieMenu(view, new FakeScheduler(), () -> false, tool -> true, tool -> {});
  private final MapPointer pointer =
      new MapPointer(
          view, tools, cursor, new DragPan(view, () -> spaceHeld), () -> cursorHidden = true, pie);

  private List<String> callsAfter(Consumer<MapPointer> mouse) {
    mouse.accept(pointer);
    return tools.getCalls();
  }

  @Test
  void drawsAStrokeWithThePrimaryButton() {
    assertThat(
            callsAfter(it -> {
              it.press(PointerButton.PRIMARY, TILE_2_3);
              it.drag(EnumSet.of(PointerButton.PRIMARY), new PointerAt(72, 56, PLAIN));
              it.release(PointerButton.PRIMARY, new PointerAt(72, 56, PLAIN));
            }))
        .containsExactly("begin 2,3", "draw 4,3", "finish");
  }

  @Test
  void drawsAStraightLineWhileControlIsHeld() {
    assertThat(callsAfter(it -> it.press(PointerButton.PRIMARY, new PointerAt(40, 56, CONTROL))))
        .containsExactly("straight", "begin 2,3");
  }

  @Test
  void queriesWithTheSecondaryButton() {
    assertThat(
            callsAfter(it -> {
              it.press(PointerButton.SECONDARY, TILE_2_3);
              it.drag(EnumSet.of(PointerButton.SECONDARY), new PointerAt(72, 56, PLAIN));
              it.release(PointerButton.SECONDARY, TILE_2_3);
            }))
        .containsExactly("query 2,3", "query next 4,3");
  }

  @Test
  void showsTheToolWhereThePointerRests() {
    assertThat(callsAfter(it -> it.move(TILE_2_3))).containsExactly("show 2,3");
  }

  @Test
  void usesNoToolWhileSpaceDragsTheMap() {
    spaceHeld = true;

    assertThat(
            callsAfter(it -> {
              it.press(PointerButton.PRIMARY, TILE_2_3);
              it.drag(EnumSet.of(PointerButton.PRIMARY), new PointerAt(72, 56, PLAIN));
              it.release(PointerButton.PRIMARY, TILE_2_3);
            }))
        .isEmpty();
  }

  @Test
  void theKeysCarryOnWhereTheMouseActed() {
    pointer.move(TILE_2_3);

    cursor.move(1, 0);

    assertThat(tools.getCalls()).containsExactly("show 2,3", "show 3,3");
  }

  @Test
  void hidesTheCursorOfTheToolWhenThePointerLeaves() {
    pointer.exit();

    assertThat(cursorHidden).isTrue();
  }

  @Test
  void findsTheTileOfTheScrolledMap() {
    view.scrollTo(160, 0);

    pointer.move(TILE_2_3);

    assertThat(view.tileAt(40, 56)).isEqualTo(new CityLocation(12, 3));
  }
}

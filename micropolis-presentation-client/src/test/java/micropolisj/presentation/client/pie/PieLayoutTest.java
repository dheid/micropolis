package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class PieLayoutTest {

  @Test
  void keepsTheDirectionsOfTheOriginal() {
    assertThat(
            PieKind.TOOL.slots().stream()
                .map(slot ->
                    slot.tool() != null ? slot.tool().name() : String.valueOf(slot.submenu()))
                .toList())
        .containsExactly("ROADS", "BULLDOZER", "ZONE", "WIRE", "RAIL", "CHALK", "BUILD", "ERASER");
  }

  @Test
  void findsTheSlotTheStrokePointsAt() {
    assertThat(PieLayout.slotAt(PieKind.TOOL, PieKind.TOOL.slots(), -40, 1)).isEqualTo(4);
  }

  @Test
  void pointsAtTheChalkWhereTheOriginalHasIt() {
    assertThat(PieLayout.slotAt(PieKind.TOOL, PieKind.TOOL.slots(), -30, 30)).isEqualTo(5);
  }

  @Test
  void drawsABoxForEveryTool() {
    assertThat(PieLayout.boxes(PieKind.TOOL, PieKind.TOOL.slots()))
        .extracting(PieBox::index)
        .containsExactly(0, 1, 2, 3, 4, 5, 6, 7);
  }

  @Test
  void putsNoEntryOverAnother() {
    assertThat(
            Arrays.stream(PieKind.values())
                .flatMap(kind ->
                    PieLayout.boxes(kind, kind.slots()).stream()
                        .flatMap(a ->
                            PieLayout.boxes(kind, kind.slots()).stream()
                                .filter(b -> a.index() < b.index() && overlap(a, b))
                                .map(b -> kind + " " + a.index() + "/" + b.index()))))
        .isEmpty();
  }

  private static boolean overlap(PieBox a, PieBox b) {
    return a.x() < b.x() + b.width()
        && b.x() < a.x() + a.width()
        && a.y() < b.y() + b.height()
        && b.y() < a.y() + a.height();
  }
}

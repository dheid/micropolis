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
        .containsExactly("ROADS", "BULLDOZER", "ZONE", "WIRE", "RAIL", "null", "BUILD", "null");
  }

  @Test
  void findsTheSlotTheStrokePointsAt() {
    assertThat(PieLayout.slotAt(PieKind.TOOL, -40, 1)).isEqualTo(4);
  }

  @Test
  void pointsAtNothingWhereTheOriginalHasChalk() {
    assertThat(PieLayout.slotAt(PieKind.TOOL, -30, 30)).isEqualTo(-1);
  }

  @Test
  void drawsNoBoxForAnEmptySlot() {
    assertThat(PieLayout.boxes(PieKind.TOOL))
        .extracting(PieBox::index)
        .containsExactly(0, 1, 2, 3, 4, 6);
  }

  @Test
  void putsNoEntryOverAnother() {
    assertThat(
            Arrays.stream(PieKind.values())
                .flatMap(kind ->
                    PieLayout.boxes(kind).stream()
                        .flatMap(a ->
                            PieLayout.boxes(kind).stream()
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

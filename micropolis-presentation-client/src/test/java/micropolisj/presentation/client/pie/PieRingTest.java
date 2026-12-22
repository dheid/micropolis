package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The ring of a pie menu grows just enough for the entries of the modern mode (#398). */
class PieRingTest {

  private static List<PieBox> boxesOfBuildMenu(int entries) {
    List<PieSlot> slots = new ArrayList<>(PieKind.BUILD.slots());
    slots.addAll(
        Collections.nCopies(
            entries - slots.size(), PieSlot.tool(MicropolisTool.WIND, 34, 34, 0, 0)));
    return PieLayout.boxes(PieKind.BUILD, slots);
  }

  @ParameterizedTest
  @ValueSource(ints = {7, 13})
  void putsNoEntryOverAnother(int entries) {
    List<PieBox> boxes = boxesOfBuildMenu(entries);

    assertThat(
            boxes.stream()
                .flatMap(a ->
                    boxes.stream()
                        .filter(b -> a.index() < b.index() && overlap(a, b))
                        .map(b -> a.index() + "/" + b.index())))
        .isEmpty();
  }

  @Test
  void staysCompactWithAllEntriesOfTheModernMode() {
    assertThat(boxesOfBuildMenu(13))
        .allMatch(box -> Math.abs(box.x()) <= 200 && Math.abs(box.y()) <= 200);
  }

  @Test
  void keepsTheBoxesOfTheClassicMenu() {
    assertThat(PieLayout.boxes(PieKind.BUILD, PieKind.BUILD.slots()))
        .extracting(PieBox::x, PieBox::y)
        .containsExactly(
            tuple(-34, 25),
            tuple(38, 0),
            tuple(27, -56),
            tuple(-22, -71),
            tuple(-79, -55),
            tuple(-90, -1));
  }

  private static boolean overlap(PieBox a, PieBox b) {
    return a.x() < b.x() + b.width()
        && b.x() < a.x() + a.width()
        && a.y() < b.y() + b.height()
        && b.y() < a.y() + a.height();
  }
}

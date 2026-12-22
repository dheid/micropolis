package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The pie menu shows a tool of the modern mode only while it is offered (#398). */
class PieOfferTest {

  @Test
  void choosesTheWindPlantFromTheBuildMenu() {
    PieMenuFixture fixture = new PieMenuFixture();
    fixture.clickTwice(0, 60);
    fixture.menu().choose(6, 400, 360);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.WIND);
  }

  @Test
  void choosesTheSolarPlantFromTheBuildMenu() {
    PieMenuFixture fixture = new PieMenuFixture();
    fixture.clickTwice(0, 60);
    fixture.menu().choose(7, 400, 360);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.SOLAR);
  }

  @Test
  void choosesTheMuseumFromTheBuildMenu() {
    PieMenuFixture fixture = new PieMenuFixture();
    fixture.clickTwice(0, 60);
    fixture.menu().choose(8, 400, 360);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.MUSEUM);
  }

  @Test
  void choosesTheTrainStationFromTheBuildMenu() {
    PieMenuFixture fixture = new PieMenuFixture();
    fixture.clickTwice(0, 60);
    fixture.menu().choose(9, 400, 360);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.TRAIN_STATION);
  }

  @Test
  void choosesTheCityHallFromTheBuildMenu() {
    PieMenuFixture fixture = new PieMenuFixture();
    fixture.clickTwice(0, 60);
    fixture.menu().choose(12, 400, 360);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.CITY_HALL);
  }

  private static List<MicropolisTool> tools(List<PieSlot> slots) {
    return slots.stream().map(PieSlot::tool).toList();
  }

  @Test
  void keepsTheMenuOfTheOriginalWithoutTheWindPlant() {
    assertThat(PieKind.BUILD.slots(tool -> tool.getRule().isEmpty()))
        .isEqualTo(PieKind.BUILD.slots());
  }

  @Test
  void addsTheWindPlantToTheBuildMenuWhenItIsOffered() {
    assertThat(tools(PieKind.BUILD.slots(tool -> true))).contains(MicropolisTool.WIND);
  }

  @Test
  void putsNoEntryOverAnotherWithTheModernTools() {
    List<PieBox> boxes = PieLayout.boxes(PieKind.BUILD, PieKind.BUILD.slots(tool -> true));

    assertThat(
            boxes.stream()
                .flatMap(a ->
                    boxes.stream()
                        .filter(b -> a.index() < b.index() && overlap(a, b))
                        .map(b -> a.index() + "/" + b.index())))
        .isEmpty();
  }

  private static boolean overlap(PieBox a, PieBox b) {
    return a.x() < b.x() + b.width()
        && b.x() < a.x() + a.width()
        && a.y() < b.y() + b.height()
        && b.y() < a.y() + a.height();
  }
}

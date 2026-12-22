package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PieMenuTest {
  private final PieMenuFixture fixture = new PieMenuFixture();

  @Test
  void choosesWithAQuickStroke() {
    fixture.stroke(400, 300, 460, 300);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.ROADS);
  }

  @Test
  void choosesWithTwoClicks() {
    fixture.clickTwice(-60, 0);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.RAIL);
  }

  @Test
  void opensASubmenuAndChoosesThere() {
    fixture.stroke(400, 300, 400, 240);
    fixture.stroke(400, 240, 350, 210);

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.RESIDENTIAL);
  }

  @Test
  void closesWithoutAChoiceOnAClickInTheMiddle() {
    fixture.click(400, 300);
    fixture.click(400, 300);

    assertThat(fixture.menu().view()).isEmpty();
  }

  @Test
  void staysOpenAfterAClickAndShowsItself() {
    fixture.click(400, 300);

    assertThat(fixture.menu().view()).get().extracting(PieView::visible).isEqualTo(true);
  }

  @Test
  void isNotDrawnBeforeTheDelay() {
    fixture.menu().press(400, 300);

    assertThat(fixture.menu().view()).get().extracting(PieView::visible).isEqualTo(false);
  }

  @Test
  void isDrawnAfterTheDelay() {
    fixture.menu().press(400, 300);
    fixture.scheduler().elapse();

    assertThat(fixture.menu().view()).get().extracting(PieView::visible).isEqualTo(true);
  }

  @Test
  void movesInwardsSoThatItFitsTheMap() {
    fixture.menu().press(0, 0);

    assertThat(fixture.menu().view())
        .get()
        .extracting(PieView::x, PieView::y)
        .containsExactly(
            PieLayout.extent(PieKind.TOOL, PieKind.TOOL.slots()).left(),
            PieLayout.extent(PieKind.TOOL, PieKind.TOOL.slots()).top());
  }
}

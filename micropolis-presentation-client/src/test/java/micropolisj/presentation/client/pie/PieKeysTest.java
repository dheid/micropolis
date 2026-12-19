package micropolisj.presentation.client.pie;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

class PieKeysTest {
  private final PieMenuFixture fixture = new PieMenuFixture();
  private final PieKeys keys = new PieKeys(fixture.menu());

  @Test
  void postsTheMenuShownAtOnce() {
    keys.open(400, 300);

    assertThat(fixture.menu().view()).get().extracting(PieView::visible).isEqualTo(true);
  }

  @Test
  void walksOverTheEmptySlots() {
    keys.open(400, 300);
    keys.turn(1);
    keys.turn(-1);
    keys.turn(-1);
    keys.turn(-1);
    keys.turn(-1);
    keys.take();

    assertThat(fixture.chosen()).containsExactly(MicropolisTool.RAIL);
  }

  @Test
  void takesNothingWithoutAHighlight() {
    keys.open(400, 300);
    keys.take();

    assertThat(fixture.chosen()).isEmpty();
  }
}

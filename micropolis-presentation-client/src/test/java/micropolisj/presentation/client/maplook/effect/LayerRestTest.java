package micropolisj.presentation.client.maplook.effect;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LayerRestTest {
  private final LayerRest rest = new LayerRest();

  @Test
  void drawsTheFirstDrawingDirectly() {
    rest.record(5_000);

    assertThat(rest.isResting()).isFalse();
  }

  @Test
  void restsAfterAHundredMillisecondsWithoutADrawing() {
    rest.record(5_000);

    rest.record(5_100);

    assertThat(rest.isResting()).isTrue();
  }

  @Test
  void doesNotRestWhenDrawnAgainSooner() {
    rest.record(5_000);

    rest.record(5_099);

    assertThat(rest.isResting()).isFalse();
  }

  @Test
  void countsTheRestFromTheLastDrawing() {
    rest.record(5_000);
    rest.record(5_200);

    rest.record(5_250);

    assertThat(rest.isResting()).isFalse();
  }
}

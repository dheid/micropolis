package micropolisj.gameplay.overlay;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SmoothingTest {

  private final OverlayGrid source = new OverlayGrid(6, 6, OverlayGrid.HALF);
  private final OverlayGrid target = new OverlayGrid(6, 6, OverlayGrid.HALF);

  @Test
  void diffusingIgnoresWhatTheTargetHeld() {
    source.setCell(1, 1, 80);
    target.setCell(2, 2, 999);

    Smoothing.diffuse(source, target);

    assertThat(target.cellAt(2, 2)).isZero();
  }

  @Test
  void diffusingCapsAtTheMaximum() {
    source.setCell(1, 1, 4000);

    Smoothing.diffuse(source, target);

    assertThat(target.cellAt(0, 1)).isEqualTo(255);
  }

  @Test
  void averagingHalvesTheValueAndTheMeanOfTheNeighbors() {
    source.setCell(1, 1, 80);
    source.setCell(0, 1, 40);

    Smoothing.average(source, target);

    assertThat(target.cellAt(1, 1)).isEqualTo(45);
  }

  @Test
  void terrainAddsHalfTheValueToTheMeanOfTheNeighbors() {
    source.setCell(1, 1, 80);
    source.setCell(0, 1, 40);

    Smoothing.blendTerrain(source, target);

    assertThat(target.cellAt(1, 1)).isEqualTo(50);
  }
}

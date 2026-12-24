package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Silence is a part of the mix: little is heard of a view with little in it. */
class AmbienceQuietTest {
  private static final int LAND = 0;
  private static final int WATER = 2;
  private static final int FACTORY = 643;

  private final AmbienceStage stage = new AmbienceStage();

  @Test
  void hearsNothingOfAnEmptyMap() {
    assertThat(stage.loopsOver(LAND)).isEmpty();
  }

  @ParameterizedTest
  @ValueSource(ints = {LAND, WATER, 10})
  void hearsOnlyOneLoopOverEmptyLandAndWater(int tile) {
    stage.getCity().buildEverywhere(FACTORY);
    stage.getCity().build(tile, 0, 60);
    stage.begin();

    assertThat(stage.getOutput().getLoops()).hasSize(1);
  }

  @ParameterizedTest
  @ValueSource(ints = {LAND, WATER, 10})
  void hearsItSoftly(int tile) {
    stage.getCity().buildEverywhere(FACTORY);
    stage.getCity().build(tile, 0, 60);
    stage.begin();

    assertThat(stage.getOutput().getLoops().values())
        .allSatisfy(level -> assertThat(level).isBetween(0.2f, 0.35f));
  }

  @Test
  void playsNoSingleSoundOverEmptyWater() {
    stage.getCity().buildEverywhere(10);
    stage.begin();
    stage.pass(600);

    assertThat(stage.getOutput().getSingles()).isEmpty();
  }

  @Test
  void leavesOutALoopWithoutAFile() {
    stage.getMissingFiles().add("machines-heavy");

    assertThat(stage.loopsOver(FACTORY)).containsOnlyKeys("city-hum");
  }

  @Test
  void leavesOutASingleSoundWithoutAFile() {
    stage.getMissingFiles().add("steam");
    stage.getCity().buildEverywhere(FACTORY);
    stage.zoomTo(48);
    stage.begin();
    stage.pass(600);

    assertThat(stage.getOutput().getSingles()).isNotEmpty().doesNotContain("steam");
  }

  @Test
  void givesThePlaceOfALoopWithoutAFileToAnother() {
    stage.getMissingFiles().add("shore");
    stage.getCity().buildEverywhere(10);
    stage.begin();

    assertThat(stage.getOutput().getLoops()).containsOnlyKeys("wind-high");
  }
}

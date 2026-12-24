package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** How each single car that passes close up is heard. */
class CarPassTest {
  private static final int TEN_MINUTES = 600;
  private static final int CLOSE = 48;
  private static final int DENSE_TRAFFIC = 144;

  /** A column in the middle of the 14 tiles that are in view close up. */
  private static final int MIDDLE_COLUMN = 6;

  private final AmbienceStage stage = new AmbienceStage();

  private void listenToDenseTraffic() {
    stage.getCity().buildEverywhere(DENSE_TRAFFIC);
    listen();
  }

  private void listen() {
    stage.zoomTo(CLOSE);
    stage.begin();
    stage.pass(TEN_MINUTES);
  }

  @Test
  void leavesEachCarOnlyItsShareOfTheLoudness() {
    listenToDenseTraffic();

    // three at once take 0.61 of the power of 0.75 that the single sounds have
    assertThat(stage.getOutput().getPassLevels()).containsOnly(0.45f);
  }

  @Test
  void passesFromSideToSideAlongARoadThatRunsAcross() {
    listenToDenseTraffic();

    assertThat(stage.getOutput().getPassStarts().getFirst().pan())
        .isNotEqualTo(stage.getOutput().getPassEnds().getFirst());
  }

  @Test
  void staysWhereItIsOnARoadThatRunsDownTheScreen() {
    stage.getCity().build(DENSE_TRAFFIC, MIDDLE_COLUMN, MIDDLE_COLUMN + 1);
    listen();

    assertThat(stage.getOutput().getPassStarts().getFirst().pan())
        .isEqualTo(stage.getOutput().getPassEnds().getFirst());
  }

  @Test
  void stepsTheTrafficLoopsBackBehindTheSingleCars() {
    stage.getCity().buildEverywhere(DENSE_TRAFFIC);
    stage.zoomTo(CLOSE);
    stage.begin();

    assertThat(stage.getOutput().getLoops().get("traffic-dense")).isLessThan(0.4f);
  }
}

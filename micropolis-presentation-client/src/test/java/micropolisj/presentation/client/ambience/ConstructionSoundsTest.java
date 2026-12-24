package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

/** The builders where a zone has grown. */
class ConstructionSoundsTest {
  private static final int TEN_MINUTES = 600;
  private static final int HALF_A_MINUTE = 30;
  private static final int CLOSE = 48;
  private static final int CLEARED_ZONE = 244;

  private final AmbienceStage stage = new AmbienceStage();

  private static void grow(StagedCity city) {
    city.build(265, 0, 10);
  }

  @Test
  void hearsBuildersWhereAZoneGrew() {
    stage.zoomTo(CLOSE);
    stage.loopsOver(CLEARED_ZONE);
    grow(stage.getCity());
    stage.pass(HALF_A_MINUTE);

    assertThat(stage.getOutput().getSingles()).contains("hammering", "saw");
  }

  @Test
  void hearsTheBuildersLeave() {
    stage.loopsOver(CLEARED_ZONE);
    grow(stage.getCity());
    stage.pass(HALF_A_MINUTE);
    int heard = stage.getOutput().getSingles().size();
    stage.pass(TEN_MINUTES);

    assertThat(stage.getOutput().getSingles()).hasSize(heard);
  }

  @Test
  void hearsNoBuildersWhereAZoneGrewLongBeforeItCameIntoView() {
    stage.loopsOver(CLEARED_ZONE);
    stage.scrollToColumn(80);
    stage.getScheduler().elapse();
    grow(stage.getCity());
    stage.getScheduler().elapse();
    stage.scrollToColumn(0);
    stage.pass(TEN_MINUTES);

    assertThat(stage.getOutput().getSingles()).isEmpty();
  }

  @Test
  void hearsNoBuildersInACityThatWasJustLoaded() {
    stage.loopsOver(CLEARED_ZONE);
    StagedCity loaded = new StagedCity();
    grow(loaded);
    stage.setCity(loaded);
    stage.pass(TEN_MINUTES);

    assertThat(stage.getOutput().getSingles()).isEmpty();
  }
}

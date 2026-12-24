package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The mix follows the view when the player scrolls and zooms. */
class AmbienceViewTest {
  private static final int PARK = 40;
  private static final int FACTORY = 643;

  private final AmbienceStage stage = new AmbienceStage();

  private void parkNextToIndustry() {
    stage.getCity().build(PARK, 0, 60);
    stage.getCity().build(FACTORY, 60, 120);
    stage.begin();
  }

  @Test
  void hearsTheIndustryAfterScrollingThere() {
    parkNextToIndustry();
    stage.scrollToColumn(80);
    stage.getScheduler().elapse();

    assertThat(stage.getOutput().getLoops())
        .containsKey("machines-heavy")
        .doesNotContainKey("birds-day");
  }

  @Test
  void looksTwiceASecond() {
    parkNextToIndustry();

    assertThat(stage.getScheduler().getRequestedDelay()).isEqualTo(500);
  }

  @Test
  void fadesToTheNewMixWithinASecond() {
    parkNextToIndustry();

    assertThat(stage.getOutput().getLastFade()).isEqualTo(Duration.ofSeconds(1));
  }

  @Test
  void hearsOnlyTheCityAsAWholeFromAfar() {
    stage.zoomTo(8);

    assertThat(stage.loopsOver(FACTORY)).containsOnlyKeys("city-hum");
  }

  @Test
  void hearsTheWindOverTheLandFromAfar() {
    stage.zoomTo(12);

    assertThat(stage.loopsOver(37)).containsOnlyKeys("wind-high");
  }

  @Test
  void isSilentBeforeTheMapIsLaidOut() {
    stage.getView().resize(0, 0);

    assertThat(stage.loopsOver(FACTORY)).isEmpty();
  }

  @Test
  void stopsLookingAtACityThatTurnedClassic() {
    parkNextToIndustry();
    stage.setMode(GameMode.CLASSIC);
    stage.getScheduler().elapse();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }
}

package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.testing.ReleaseProbe;
import org.junit.jupiter.api.Test;

class AmbienceReleaseTest {
  private final AmbienceStage stage = new AmbienceStage();

  @Test
  void keepsNoCityThatWasReplaced() {
    ReleaseProbe replaced = showCityThenAnother();

    assertThat(replaced.isReleased()).isTrue();
  }

  private ReleaseProbe showCityThenAnother() {
    StagedCity city = new StagedCity();
    stage.setCity(city);
    stage.loopsOver(643);
    stage.pass(60);
    stage.setCity(new StagedCity());
    stage.pass(1);
    return new ReleaseProbe(city);
  }

  @Test
  void keepsNoCityOnceItIsSilent() {
    ReleaseProbe silenced = showCityThenSilence();

    assertThat(silenced.isReleased()).isTrue();
  }

  private ReleaseProbe showCityThenSilence() {
    StagedCity city = new StagedCity();
    stage.setCity(city);
    stage.loopsOver(643);
    stage.getAmbience().follow(/* gameRunning= */ false, /* windowVisible= */ true);
    stage.setCity(new StagedCity());
    return new ReleaseProbe(city);
  }
}

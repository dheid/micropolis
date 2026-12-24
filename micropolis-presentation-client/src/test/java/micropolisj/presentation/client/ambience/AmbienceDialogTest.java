package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** While a dialog is open the last mix goes on, 4 dB softer and without a timer. */
class AmbienceDialogTest {
  private static final GameOptions OPTIONS = GameOptions.defaults();

  private final AmbienceStage stage = new AmbienceStage();

  @BeforeEach
  void openADialogOverTheIndustry() {
    stage.loopsOver(643);
    stage.getAmbience().setDialogOpen(true);
  }

  @Test
  void isFourDecibelsSofter() {
    assertThat(20 * Math.log10(stage.getOutput().getSoftened())).isCloseTo(-4, within(0.1));
  }

  @Test
  void playsOn() {
    assertThat(stage.getOutput().getLoops()).containsKey("machines-heavy");
  }

  @Test
  void needsNoTimer() {
    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void isAsLoudAsBeforeAfterwards() {
    stage.getAmbience().setDialogOpen(false);

    assertThat(stage.getOutput().getSoftened()).isOne();
  }

  @Test
  void looksAtTheViewAgainAfterwards() {
    stage.getAmbience().setDialogOpen(false);

    assertThat(stage.getScheduler().activeTasks()).isOne();
  }

  @Test
  void letsTheVolumeOfTheSettingsBeHeardAtOnce() {
    stage.getAmbience().apply(OPTIONS.withAmbienceVolume(25));

    assertThat(stage.getOutput().getVolume()).isEqualTo(0.25);
  }

  @Test
  void isHeardAsSoonAsItIsSwitchedOnInTheSettings() {
    stage.getAmbience().apply(OPTIONS.withAmbience(false));
    stage.getAmbience().apply(OPTIONS);

    assertThat(stage.getOutput().getLoops()).containsKey("machines-heavy");
  }
}

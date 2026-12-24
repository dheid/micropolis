package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.GameOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Whatever makes the ambience silent also stops its timer, so that it costs no energy. */
class AmbienceSilenceTest {
  private final AmbienceStage stage = new AmbienceStage();

  @BeforeEach
  void fillTheView() {
    stage.getCity().buildEverywhere(643);
  }

  private void silenceBy(SilenceReason reason) {
    Ambience ambience = stage.getAmbience();
    GameOptions options = GameOptions.defaults();
    switch (reason) {
      case SWITCHED_OFF -> ambience.apply(options.withAmbience(false));
      case VOLUME_OF_0 -> ambience.apply(options.withAmbienceVolume(0));
      case PAUSED -> ambience.follow(/* gameRunning= */ false, /* windowVisible= */ true);
      case MINIMIZED -> ambience.follow(/* gameRunning= */ true, /* windowVisible= */ false);
      case SAVING_BATTERY -> {
        stage.setSavingBattery(true);
        ambience.follow(/* gameRunning= */ true, /* windowVisible= */ true);
      }
      case CLASSIC_MODE -> {
        stage.setMode(GameMode.CLASSIC);
        ambience.apply(options);
      }
    }
  }

  @ParameterizedTest
  @EnumSource
  void needsNoTimerWhileItIsSilent(SilenceReason reason) {
    stage.begin();
    silenceBy(reason);

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @ParameterizedTest
  @EnumSource
  void fadesOutOnce(SilenceReason reason) {
    stage.begin();
    silenceBy(reason);
    silenceBy(reason);

    assertThat(stage.getOutput().getFadeOuts()).hasSize(1);
  }

  @ParameterizedTest
  @EnumSource
  void neverStartsWhileThereIsAReason(SilenceReason reason) {
    silenceBy(reason);
    stage.getAmbience().apply(optionsWith(reason));

    assertThat(stage.getOutput().getLoops()).isEmpty();
  }

  /** The game runs in sight unless that is the reason, and the settings are as the reason says. */
  private GameOptions optionsWith(SilenceReason reason) {
    boolean running = reason != SilenceReason.PAUSED;
    boolean visible = reason != SilenceReason.MINIMIZED;
    GameOptions options = GameOptions.defaults();
    stage.getAmbience().follow(running, visible);
    return List.of(SilenceReason.SWITCHED_OFF, SilenceReason.VOLUME_OF_0).contains(reason)
        ? options.withAmbience(false)
        : options;
  }

  @ParameterizedTest
  @EnumSource
  void comesBackWhenTheReasonIsGone(SilenceReason reason) {
    stage.begin();
    silenceBy(reason);
    stage.setSavingBattery(false);
    stage.setMode(GameMode.MODERN);
    stage.begin();

    assertThat(stage.getOutput().getLoops()).containsKey("machines-heavy");
  }
}

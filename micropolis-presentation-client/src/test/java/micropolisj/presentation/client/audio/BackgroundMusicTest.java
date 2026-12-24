package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Random;
import micropolisj.foundation.timing.FakeScheduler;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.GameOptions;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class BackgroundMusicTest {
  private static final String LOUDEST = "volume 100";

  private final RecordingMusicOutput output = new RecordingMusicOutput();
  private final BackgroundMusic music =
      new BackgroundMusic(
          output,
          MusicStage.repertoireOf(),
          new FakeScheduler(),
          new SteppingClock(),
          new Random(1),
          () ->
              new MusicScene(
                  "city",
                  GameMode.MODERN,
                  0,
                  /* inhabited= */ true,
                  MapLight.DAY,
                  disaster -> false));
  private final GameOptions on = GameOptions.defaults().withMusic(true).withMusicVolume(100);

  // the square of the setting, because the ear does not hear amplitude linearly
  @ParameterizedTest
  @CsvSource({"0, 0", "50, 25", "60, 36", "100, 100"})
  void turnsTheSettingIntoAnAmplitude(int setting, int amplitudePercent) {
    music.apply(on.withMusicVolume(setting));

    assertThat(output.getCalls()).containsExactly("volume " + amplitudePercent);
  }

  @Test
  void fadesOutWhenTheMusicIsSwitchedOff() {
    music.apply(on);

    music.apply(on.withMusic(false));

    assertThat(output.getCalls()).containsExactly(LOUDEST, LOUDEST, "fadeOut PT2S");
  }

  @Test
  void fadesNothingOutWhileTheMusicStaysOff() {
    music.apply(on.withMusic(false));

    music.apply(on.withMusic(false));

    assertThat(output.getCalls()).containsExactly(LOUDEST, LOUDEST);
  }

  @Test
  void closesTheOutput() {
    music.close();

    assertThat(output.getCalls()).containsExactly("close");
  }
}

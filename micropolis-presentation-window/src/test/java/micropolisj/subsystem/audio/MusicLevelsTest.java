package micropolisj.subsystem.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.time.Duration;
import micropolisj.subsystem.audio.sample.StereoAudio;
import org.junit.jupiter.api.Test;

class MusicLevelsTest {

  private static final Duration SECOND = Duration.ofSeconds(1);

  private final MusicLevels levels = new MusicLevels();

  private double after(Duration time) {
    double gain = 1;
    for (int i = 0; i < StereoAudio.frames(time); i++) {
      gain = levels.next();
    }
    return gain;
  }

  @Test
  void followsTheVolumeAtOnce() {
    levels.setVolume(0.5);

    assertThat(after(Duration.ofMillis(30))).isEqualTo(0.5);
  }

  @Test
  void movesToTheVolumeInSmallSteps() {
    levels.setVolume(0);

    assertThat(levels.next()).isGreaterThan(0.99);
  }

  @Test
  void staysSoftUntilItIsSoftenedAgain() {
    levels.soften(0.25, SECOND);

    assertThat(after(Duration.ofSeconds(60))).isEqualTo(0.25);
  }

  @Test
  void holdsADip() {
    levels.dip(0.5, SECOND, SECOND);

    assertThat(after(Duration.ofMillis(1900))).isEqualTo(0.5);
  }

  @Test
  void comesBackFromADipByItself() {
    levels.dip(0.5, SECOND, SECOND);

    assertThat(after(Duration.ofSeconds(3))).isEqualTo(1);
  }

  @Test
  void multipliesTheVolumeTheSofteningAndTheDip() {
    levels.setVolume(0.5);
    levels.soften(0.5, SECOND);
    levels.dip(0.5, SECOND, SECOND);

    assertThat(after(Duration.ofMillis(1500))).isCloseTo(0.125, within(1e-9));
  }

  @Test
  void forgetsADipWhileNothingPlays() {
    levels.dip(0.5, SECOND, SECOND);
    levels.settle();

    assertThat(levels.next()).isEqualTo(1);
  }
}

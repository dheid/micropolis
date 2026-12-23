package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MusicStyle;
import org.junit.jupiter.api.Test;

/** When there is a silence instead of the music of the classic mode. */
class ClassicMusicSilenceTest {
  private static final String FIRST = "classic-1";
  private static final String MODERN = "village-day";

  private final MusicStage stage = ClassicCity.withPieces(FIRST, "classic-2", "classic-3");

  @Test
  void isSilentForAWhileAfterTwoPieces() {
    ClassicCity.hear(stage, 2);
    stage.finishPiece();

    assertThat(stage.wake()).isBetween(Duration.ofMinutes(1), Duration.ofMinutes(2));
  }

  @Test
  void repeatsTheOnlyPieceAfterALongSilence() {
    MusicStage city = ClassicCity.withPieces("classic-2");
    city.play();
    city.finishPiece();

    assertThat(city.wake()).isBetween(Duration.ofMinutes(3), Duration.ofMinutes(5));
  }

  @Test
  void isSilentWithoutAnyOfThePieces() {
    MusicStage city = ClassicCity.withPieces(MODERN);

    city.play();

    assertThat(city.played()).isEmpty();
  }

  @Test
  void runsNoTimerWithoutAnyOfThePieces() {
    MusicStage city = ClassicCity.withPieces(MODERN);

    city.play();

    assertThat(city.getScheduler().activeTasks()).isZero();
  }

  @Test
  void isSilentUntilThePlayerSwitchesTheMusicOfTheClassicModeOn() {
    stage.setClassicModeMusic(false);

    stage.play();

    assertThat(stage.played()).isEmpty();
  }

  @Test
  void isSilentWhateverTheStyleOfTheModernMode() {
    stage.setClassicModeMusic(false);
    stage.setStyle(MusicStyle.CLASSIC);

    stage.play();

    assertThat(stage.played()).isEmpty();
  }

  @Test
  void isNotSilentInTheModernModeWithoutTheSwitchOfTheClassicMode() {
    stage.setMode(GameMode.MODERN);
    stage.setStyle(MusicStyle.CLASSIC);
    stage.setClassicModeMusic(false);

    stage.play();

    assertThat(stage.played()).containsExactly(FIRST);
  }
}

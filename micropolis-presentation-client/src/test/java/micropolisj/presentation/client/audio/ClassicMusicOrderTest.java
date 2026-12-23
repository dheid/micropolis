package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapLight;
import micropolisj.presentation.client.setting.MusicStyle;
import org.junit.jupiter.api.Test;

/** Which piece follows which in the music of the classic mode. */
class ClassicMusicOrderTest {
  private static final String FIRST = "classic-1";
  private static final String SECOND = "classic-2";
  private static final String THIRD = "classic-3";
  private static final String MODERN = "village-day";

  private final MusicStage stage = ClassicCity.withPieces(FIRST, SECOND, THIRD, MODERN);

  @Test
  void playsThePiecesInTurn() {
    ClassicCity.hear(stage, 5);

    assertThat(stage.played()).containsExactly(FIRST, SECOND, THIRD, FIRST, SECOND);
  }

  @Test
  void followsNeitherTheLightNorTheCity() {
    stage.play();
    stage.setLight(MapLight.NIGHT);
    stage.setCityClass(3);
    stage.setInhabited(false);

    stage.finishPiece();

    assertThat(stage.played()).containsExactly(FIRST, SECOND);
  }

  @Test
  void crossfadesFromOnePieceToTheNext() {
    ClassicCity.hear(stage, 2);

    assertThat(stage.getOutput().getFadeIns())
        .containsExactly(Duration.ofSeconds(20), MusicOutput.CROSSFADE);
  }

  @Test
  void keepsTheOrderWhenTheCityGrowsDuringTheSilence() {
    ClassicCity.hear(stage, 2);
    stage.finishPiece();
    stage.setCityClass(3);

    stage.wake();

    assertThat(stage.played()).containsExactly(FIRST, SECOND, THIRD);
  }

  @Test
  void leavesOutAMissingPiece() {
    MusicStage city = ClassicCity.withPieces(FIRST, THIRD);

    ClassicCity.hear(city, 3);

    assertThat(city.played()).containsExactly(FIRST, THIRD, FIRST);
  }

  @Test
  void playsThePiecesInTurnAsTheStyleOfTheModernModeToo() {
    stage.setMode(GameMode.MODERN);
    stage.setStyle(MusicStyle.CLASSIC);

    ClassicCity.hear(stage, 4);

    assertThat(stage.played()).containsExactly(FIRST, SECOND, THIRD, FIRST);
  }

  @Test
  void goesOnInTurnAfterMusicOfTheModernMode() {
    stage.play();
    stage.setMode(GameMode.MODERN);
    stage.play();
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.played()).containsExactly(FIRST, MODERN, SECOND);
  }
}

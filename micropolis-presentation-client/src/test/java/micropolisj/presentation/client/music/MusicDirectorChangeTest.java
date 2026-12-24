package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.foundation.audio.MusicListener;
import micropolisj.foundation.audio.MusicOutput;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

class MusicDirectorChangeTest {
  private static final int CITY = 2;

  private final MusicStage stage = new MusicStage("village-day", "village-night", "city-night");

  @Test
  void fadesTheFirstPieceInSlowlyAndTheNextOneOverTheCrossfade() {
    stage.play();

    stage.finishPiece();
    stage.wake();

    assertThat(stage.getOutput().getFadeIns())
        .containsExactly(Duration.ofSeconds(20), MusicOutput.CROSSFADE);
  }

  @Test
  void leavesThePieceAloneWhenNightFallsAndTheCityGrows() {
    stage.play();
    stage.setLight(MapLight.NIGHT);
    stage.setCityClass(CITY);

    stage.play();

    assertThat(stage.played()).containsExactly("village-day");
  }

  @Test
  void choosesByTheNewClassAndTimeOfDayAfterThePiece() {
    stage.play();
    stage.setLight(MapLight.NIGHT);
    stage.setCityClass(CITY);

    stage.finishPiece();
    stage.wake();

    assertThat(stage.played()).hasSize(2).element(1).asString().endsWith("-night");
  }

  @Test
  void playsNothingInTheClassicMode() {
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.played()).isEmpty();
  }

  @Test
  void fadesOutWhenThePlayerChangesTheCityToTheClassicMode() {
    stage.play();
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.getOutput().getCalls()).contains("fadeOut PT2S");
  }

  @Test
  void letsThePiecePlayOnWhenAClassicCityIsLoaded() {
    stage.play();
    stage.setCity(new Object());
    stage.setMode(GameMode.CLASSIC);

    stage.play();

    assertThat(stage.getOutput().getCalls()).noneMatch(call -> call.startsWith("fadeOut"));
  }

  @Test
  void startsNoPieceAfterThePieceOfALoadedClassicCity() {
    stage.play();
    stage.setCity(new Object());
    stage.setMode(GameMode.CLASSIC);

    stage.finishPiece();

    assertThat(stage.played()).hasSize(1);
  }

  @Test
  void runsNoTimerWhenAClassicCityIsLoadedAsThePieceEnds() {
    stage.play();
    MusicListener report = stage.getOutput().getListener();
    report.endingSoon();
    stage.setCity(new Object());
    stage.setMode(GameMode.CLASSIC);
    stage.play();

    report.ended();

    assertThat(stage.getScheduler().activeTasks()).isZero();
  }

  @Test
  void startsAgainWhenTheCityReturnsToTheModernMode() {
    stage.play();
    stage.setMode(GameMode.CLASSIC);
    stage.play();
    stage.setMode(GameMode.MODERN);

    stage.play();

    assertThat(stage.played()).hasSize(2);
  }
}

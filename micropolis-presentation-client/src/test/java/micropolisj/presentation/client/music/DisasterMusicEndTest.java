package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;

/** When the music of a disaster ends. */
class DisasterMusicEndTest {
  private static final String FADE_OUT = "fadeOut PT8S";

  private final DisasterStage stage = DisasterStage.playing();

  @Test
  void playsForAtLeast45Seconds() {
    stage.strike(Disaster.EARTHQUAKE);
    stage.overcome();

    assertThat(stage.getCity().wake()).isEqualTo(Duration.ofSeconds(45));
  }

  @Test
  void fadesOutAfterAShortDisaster() {
    stage.strike(Disaster.EARTHQUAKE);
    stage.overcome();

    stage.getCity().wake();

    assertThat(stage.calls()).endsWith(FADE_OUT);
  }

  @Test
  void goesOnWhileTheDangerLasts() {
    stage.strike(Disaster.TORNADO);

    stage.getCity().wake();
    stage.getCity().wake();

    assertThat(stage.calls()).doesNotContain(FADE_OUT);
  }

  @Test
  void fadesOutWithinASecondWhenALongDisasterIsOver() {
    stage.strike(Disaster.TORNADO);
    stage.getCity().wake();
    stage.overcome();

    stage.pass(Duration.ofSeconds(1));
    stage.getCity().getScheduler().elapse();

    assertThat(stage.calls()).endsWith(FADE_OUT);
  }

  @Test
  void keepsThePieceWhenAnotherDisasterStrikesMeanwhile() {
    stage.strike(Disaster.FIRE);

    stage.strike(Disaster.MONSTER);

    assertThat(stage.getCity().played()).hasSize(2).endsWith(DisasterStage.FIRE);
  }

  @Test
  void goesOnUntilTheSecondDisasterIsOverToo() {
    stage.strike(Disaster.FIRE);
    stage.strike(Disaster.MONSTER);
    stage.getCity().getDangers().remove(Disaster.FIRE);

    stage.getCity().wake();

    assertThat(stage.calls()).doesNotContain(FADE_OUT);
  }
}

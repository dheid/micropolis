package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.Disaster;
import org.junit.jupiter.api.Test;

/** What follows the music of a disaster. */
class DisasterMusicAfterwardsTest {
  private final DisasterStage stage = DisasterStage.playing();

  @Test
  void letsTheProgramGoOnAfterTheFadeOutAndAShortSilence() {
    stage.strike(Disaster.FIRE);
    stage.overcome();
    stage.getCity().wake();

    assertThat(stage.getCity().wake()).isEqualTo(Duration.ofSeconds(16));
  }

  @Test
  void goesOnWithAnotherPieceThanTheOneItCutOff() {
    stage.strike(Disaster.FIRE);
    String cutOff = stage.getCity().played().get(0);
    stage.overcome();
    stage.getCity().wake();

    stage.getCity().wake();

    assertThat(stage.getCity().played())
        .hasSize(3)
        .last()
        .isIn(DisasterStage.DAY, DisasterStage.OTHER_DAY)
        .isNotEqualTo(cutOff);
  }

  @Test
  void returnsToTheOnlyPieceOfTheCityAfterTheSameSilence() {
    DisasterStage small =
        new DisasterStage(new MusicStage(DisasterStage.DAY, DisasterStage.NATURE));
    small.getCity().play();
    small.sitOut(Disaster.FLOOD);

    small.getCity().wake();

    assertThat(small.getCity().played())
        .containsExactly(DisasterStage.DAY, DisasterStage.NATURE, DisasterStage.DAY);
  }

  @Test
  void isSilentWhenTheDisasterOutlastsThePiece() {
    stage.strike(Disaster.FIRE);

    stage.getCity().finishPiece();
    stage.getCity().wake();

    assertThat(stage.getCity().played()).hasSize(2);
  }

  @Test
  void letsTheProgramGoOnEightSecondsAfterADisasterThatOutlastedThePiece() {
    stage.strike(Disaster.FIRE);
    stage.getCity().finishPiece();
    stage.overcome();
    stage.getCity().wake();

    assertThat(stage.getCity().wake()).isEqualTo(Duration.ofSeconds(8));
  }
}

package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import micropolisj.gameplay.Disaster;
import micropolisj.gameplay.setting.GameMode;
import org.junit.jupiter.api.Test;

/** The five minutes between two pieces of disasters. */
class DisasterMusicRespiteTest {
  private static final Duration RESPITE = Duration.ofMinutes(5);

  private final DisasterStage stage = DisasterStage.playing();

  @Test
  void leavesTheMusicAloneWhenADisasterFollowsSoon() {
    stage.sitOut(Disaster.FIRE);
    stage.pass(RESPITE.minusSeconds(1));

    stage.strike(Disaster.MONSTER);

    assertThat(stage.getCity().played()).hasSize(2);
  }

  @Test
  void playsAgainAfterFiveMinutes() {
    stage.sitOut(Disaster.FIRE);
    stage.pass(RESPITE);

    stage.strike(Disaster.MONSTER);

    assertThat(stage.getCity().played()).endsWith(DisasterStage.MONSTER);
  }

  @Test
  void countsFromTheEndOfAPieceThatRangOut() {
    stage.strike(Disaster.FIRE);
    stage.getCity().finishPiece();
    stage.pass(RESPITE);
    stage.overcome();
    stage.getCity().getScheduler().elapse();

    stage.strike(Disaster.MONSTER);

    assertThat(stage.getCity().played()).endsWith(DisasterStage.MONSTER);
  }

  @Test
  void holdsForTheNextCityToo() {
    stage.sitOut(Disaster.FIRE);
    stage.getCity().beginGame(GameMode.MODERN);

    stage.strike(Disaster.MONSTER);

    assertThat(stage.getCity().played()).doesNotContain(DisasterStage.MONSTER);
  }
}

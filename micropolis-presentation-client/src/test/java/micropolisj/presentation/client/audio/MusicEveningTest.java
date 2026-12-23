package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.Collections;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

/** Three hours of play in a village at night with the pieces of the first release. */
class MusicEveningTest {
  private static final Duration EVENING = Duration.ofHours(3);
  private static final int ABOUT_FOUR_TIMES_AN_HOUR = 4 * 3;

  private final MusicStage stage =
      new MusicStage(
          "village-day",
          "village-day-2",
          "village-night",
          "village-night-2",
          "town-day",
          "town-night",
          "city-day",
          "city-night",
          "metropolis-day",
          "metropolis-night");

  @Test
  void repeatsNoPieceMoreThanAboutFourTimesAnHour() {
    stage.getClock().set(LocalTime.of(20, 0));
    stage.setLight(MapLight.TIME_OF_DAY);
    Instant end = stage.getClock().instant().plus(EVENING);

    stage.play();
    while (stage.getClock().instant().isBefore(end)) {
      if (stage.getScheduler().activeTasks() == 0) {
        stage.finishPiece();
      } else {
        stage.wake();
      }
    }

    assertThat(stage.played())
        .containsOnly("village-night", "village-night-2")
        .allMatch(
            piece -> Collections.frequency(stage.played(), piece) <= ABOUT_FOUR_TIMES_AN_HOUR);
  }
}

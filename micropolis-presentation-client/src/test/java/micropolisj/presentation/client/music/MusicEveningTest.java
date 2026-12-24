package micropolisj.presentation.client.music;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.IntStream;
import micropolisj.presentation.client.setting.MapLight;
import org.junit.jupiter.api.Test;

/** Three hours of play in a village at night with the pieces of the first release. */
class MusicEveningTest {
  private static final Duration EVENING = Duration.ofHours(3);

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
  void playsThroughTheEveningWithoutTheSamePieceTwiceInARow() {
    stage.getClock().set(LocalTime.of(20, 0));
    stage.setLight(MapLight.TIME_OF_DAY);
    Instant end = stage.getClock().instant().plus(EVENING);

    stage.play();
    while (stage.getClock().instant().isBefore(end)) {
      stage.finishPiece();
      stage.wake();
    }

    List<String> played = stage.played();
    assertThat(IntStream.range(1, played.size()))
        .hasSizeGreaterThan(30)
        .noneMatch(i -> played.get(i).equals(played.get(i - 1)));
  }
}

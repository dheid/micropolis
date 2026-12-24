package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.presentation.client.audio.SoundStage;
import org.junit.jupiter.api.Test;

/** The gaps between single sounds, looked at every half second for an hour. */
class SingleSoundsTest {
  private static final int LOOK_MILLIS = 500;
  private static final int LOOKS = 7200;
  private static final SingleSound BELL = SingleSound.closeUp("bell", 20);
  private static final SingleSound HORN = SingleSound.carrying("horn", 20);

  private static final Optional<CityLocation> PLACE = Optional.of(new CityLocation(0, 0));

  private final RecordingAmbienceOutput output = new RecordingAmbienceOutput();

  private SingleSounds seeded(int seed) {
    return new SingleSounds(
        output,
        new AmbienceFiles(AmbienceStage.variantsOfAll()),
        new SoundStage(() -> new CityRect(0, 0, 40, 30)),
        new Random(seed));
  }

  /** The times between the sounds in milliseconds. */
  private List<Integer> gapsOf(SingleSounds singles, ZoomRange zoom, SingleSound... sounds) {
    List<Integer> gaps = new ArrayList<>();
    int gap = 0;
    for (int look = 0; look < LOOKS; look++) {
      int before = output.getSingles().size();
      singles.advance(LOOK_MILLIS, 1, zoom);
      for (SingleSound sound : sounds) {
        singles.offer(sound, () -> PLACE);
      }
      gap += LOOK_MILLIS;
      if (output.getSingles().size() > before) {
        gaps.add(gap);
        gap = 0;
      }
    }
    return gaps.subList(1, gaps.size());
  }

  @Test
  void waitsFromHalfToOneAndAHalfTimesTheGap() {
    assertThat(gapsOf(seeded(7), ZoomRange.NEAR, BELL))
        .allSatisfy(gap -> assertThat(gap).isBetween(10_000, 30_500));
  }

  @Test
  void isNeverHeardLikeAClock() {
    assertThat(gapsOf(seeded(7), ZoomRange.NEAR, BELL).stream().distinct()).hasSizeGreaterThan(20);
  }

  @Test
  void repeatsTheSameGapsWithTheSameSeed() {
    assertThat(gapsOf(seeded(7), ZoomRange.NEAR, BELL))
        .isEqualTo(gapsOf(seeded(7), ZoomRange.NEAR, BELL));
  }

  @Test
  void waitsTwiceAsLongFromTheMiddle() {
    assertThat(gapsOf(seeded(7), ZoomRange.MIDDLE, HORN))
        .allSatisfy(gap -> assertThat(gap).isBetween(20_000, 60_500));
  }

  @Test
  void restsBetweenDifferentSounds() {
    assertThat(gapsOf(seeded(7), ZoomRange.NEAR, BELL, HORN))
        .allSatisfy(gap -> assertThat(gap).isGreaterThanOrEqualTo(SingleSounds.REST_MILLIS));
  }

  @Test
  void keepsWaitingWithoutAPlace() {
    SingleSounds singles = seeded(7);
    singles.advance(0, 1, ZoomRange.NEAR);
    singles.offer(BELL, Optional::empty);
    singles.advance(20_000, 1, ZoomRange.NEAR);
    singles.offer(BELL, Optional::empty);

    assertThat(output.getSingles()).isEmpty();
  }

  @Test
  void doesNotStartAtOnceWhatWasOutOfViewForLong() {
    SingleSounds singles = seeded(7);
    singles.advance(0, 1, ZoomRange.NEAR);
    singles.offer(BELL, Optional::empty);
    singles.advance(600_000, 1, ZoomRange.NEAR);
    singles.offer(BELL, () -> PLACE);

    assertThat(output.getSingles()).isEmpty();
  }

  @Test
  void looksForAPlaceAgainOnlyAfterAWhile() {
    SingleSounds singles = seeded(7);
    AtomicInteger searches = new AtomicInteger();
    Supplier<Optional<CityLocation>> nowhere =
        () -> {
          searches.incrementAndGet();
          return Optional.empty();
        };
    for (int look = 0; look < 120; look++) {
      singles.advance(LOOK_MILLIS, 1, ZoomRange.NEAR);
      singles.offer(BELL, nowhere);
    }

    assertThat(searches.get()).isBetween(1, 13);
  }
}

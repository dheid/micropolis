package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.stream.IntStream;
import micropolisj.foundation.map.CityLocation;
import org.junit.jupiter.api.Test;

/** The ding of a building that rose a step: several of them climb one chord. */
class ZoneGrownSoundTest {
  private static final CityLocation TILE = new CityLocation(20, 15);

  private static final String FIRST = "zone-grown-1";

  private final NewSoundsFixture fixture = new NewSoundsFixture();
  private final ZoneGrownSound reward =
      new ZoneGrownSound(fixture.getSounds(), fixture.getClock()::get);

  private void growAfter(long milliseconds) {
    fixture.getClock().addAndGet(milliseconds);
    reward.accept(TILE);
  }

  @Test
  void climbsTheChordAndStaysOnTheHighestNote() {
    IntStream.range(0, 5).forEach(i -> growAfter(500));

    assertThat(fixture.played())
        .containsExactly(FIRST, "zone-grown-2", "zone-grown-3", "zone-grown-4", "zone-grown-4");
  }

  @Test
  void startsAgainAfterTwoSecondsOfRest() {
    growAfter(0);
    growAfter(2000);

    assertThat(fixture.played()).containsExactly(FIRST, FIRST);
  }

  @Test
  void climbsOnShortlyBeforeTheRestIsOver() {
    growAfter(0);
    growAfter(1999);

    assertThat(fixture.played()).containsExactly(FIRST, "zone-grown-2");
  }

  @Test
  void dropsADingRightAfterAnother() {
    growAfter(0);
    growAfter(149);
    growAfter(1);

    assertThat(fixture.played()).containsExactly(FIRST, "zone-grown-2");
  }

  @Test
  void isHeardAtMostSixTimesInTenSeconds() {
    IntStream.range(0, 30).forEach(i -> growAfter(300));

    assertThat(fixture.played()).hasSize(6);
  }

  @Test
  void isHeardAgainOnceTheTenSecondsAreOver() {
    IntStream.range(0, 6).forEach(i -> growAfter(200));
    growAfter(10_000);

    assertThat(fixture.played()).hasSize(7).last().isEqualTo(FIRST);
  }

  @Test
  void isSilentInTheClassicMode() {
    fixture.getSet().set(SoundSet.classic());
    growAfter(0);

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void isSilentWithoutItsFiles() {
    fixture.getMissing().add("zone-grown");
    growAfter(0);

    assertThat(fixture.played()).isEmpty();
  }
}

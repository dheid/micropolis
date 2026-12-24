package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import org.junit.jupiter.api.Test;

/** How a sound changes outside a view that shows the tiles from 10 to 20 down. */
class SoundStageDistanceTest {
  private final SoundStage stage = new SoundStage(() -> new CityRect(10, 10, 21, 11));

  private SoundPlacement modern(int x, int y, SoundFamily family) {
    return stage.placementOf(new CityLocation(x, y), family, SoundSet.modern());
  }

  @Test
  void makesASoundOutsideTheViewDullerBeforeItIsQuiet() {
    SoundPlacement placement = modern(20, 25, SoundFamily.BUILDING);

    assertThat(placement)
        .satisfies(
            near -> assertThat(near.highs()).isCloseTo(0.5f, within(1e-6f)),
            near -> assertThat(near.level()).isCloseTo(0.875f, within(1e-6f)));
  }

  @Test
  void keepsADisasterFarOutsideTheViewAtTheFloor() {
    assertThat(modern(20, 99, SoundFamily.DISASTER)).isEqualTo(new SoundPlacement(0, 0.25f, 0));
  }

  @Test
  void keepsAWarningFarOutsideTheViewAtTheFloor() {
    assertThat(modern(20, 99, SoundFamily.WARNING).level()).isEqualTo(0.25f);
  }

  @Test
  void silencesOtherSoundsBeyondTheFarthestDistance() {
    assertThat(modern(20, 99, SoundFamily.AMBIENCE).level()).isZero();
  }
}

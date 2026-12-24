package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.audio.SoundFamily;
import micropolisj.foundation.audio.SoundPlacement;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import org.junit.jupiter.api.Test;

/** The view of these tests shows the tiles from 10 to 30 across, the middle one being 20. */
class SoundStageTest {
  private final SoundStage stage = new SoundStage(() -> new CityRect(10, 10, 21, 11));

  private SoundPlacement modern(int x, int y, SoundFamily family) {
    return stage.placementOf(new CityLocation(x, y), family, SoundSet.modern());
  }

  @Test
  void centresASoundInTheMiddleOfTheView() {
    assertThat(modern(20, 15, SoundFamily.BUILDING)).isEqualTo(SoundPlacement.CENTRED);
  }

  @Test
  void pansASoundAtTheLeftEdgeToTheLeft() {
    assertThat(modern(10, 15, SoundFamily.BUILDING).pan()).isBetween(-0.7f, -0.6f);
  }

  @Test
  void pansASoundAtTheRightEdgeToTheRight() {
    assertThat(modern(30, 15, SoundFamily.BUILDING).pan()).isBetween(0.6f, 0.7f);
  }

  @Test
  void neverPansASoundOntoOneEarAlone() {
    assertThat(modern(100, 15, SoundFamily.BUILDING).pan()).isEqualTo(0.7f);
  }

  @Test
  void keepsASoundInTheViewAtFullLevel() {
    assertThat(modern(10, 10, SoundFamily.BUILDING).level()).isEqualTo(1);
  }

  @Test
  void centresSoundsOfTheInterfaceAndTheNewsWhereverTheyAreReported() {
    assertThat(
            new SoundPlacement[] {
              modern(99, 99, SoundFamily.INTERFACE), modern(99, 99, SoundFamily.NEWS)
            })
        .containsOnly(SoundPlacement.CENTRED);
  }

  @Test
  void leavesTheClassicModeCentredAndFull() {
    assertThat(
            stage.placementOf(new CityLocation(99, 99), SoundFamily.BUILDING, SoundSet.classic()))
        .isEqualTo(SoundPlacement.CENTRED);
  }

  @Test
  void centresEverySoundBeforeTheMapIsLaidOut() {
    SoundStage unseen = new SoundStage(CityRect::new);

    assertThat(
            unseen.placementOf(new CityLocation(99, 99), SoundFamily.BUILDING, SoundSet.modern()))
        .isEqualTo(SoundPlacement.CENTRED);
  }
}

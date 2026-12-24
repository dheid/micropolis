package micropolisj.presentation.client.audio;

import static org.assertj.core.api.Assertions.assertThat;

import micropolisj.foundation.map.CityLocation;
import micropolisj.gameplay.tool.MicropolisTool;
import org.junit.jupiter.api.Test;

/** The tick that answers each further tile of a stroke. */
class DragTickTest {
  private static final CityLocation TILE = new CityLocation(20, 15);

  private final BuildSoundsFixture fixture = new BuildSoundsFixture();

  private void drag() {
    fixture.getBuilding().dragged(TILE);
  }

  @Test
  void ticks() {
    drag();

    assertThat(fixture.played()).containsExactly("modern/drag-tick");
  }

  @Test
  void ticksAreNotCloserTogetherThanTheSoundsOfBuilding() {
    drag();
    fixture.getClock().addAndGet(59);
    drag();
    fixture.getClock().addAndGet(1);
    drag();

    assertThat(fixture.played()).hasSize(2);
  }

  @Test
  void doesNotKeepTheBuildingSoundFromBeingHeard() {
    drag();

    fixture.getBuilding().built(MicropolisTool.ROADS, TILE);

    assertThat(fixture.played()).containsExactly("modern/drag-tick", "modern/build-road");
  }

  @Test
  void isSilentWithTheClassicSet() {
    fixture.getSet().set(SoundSet.classic());

    drag();

    assertThat(fixture.played()).isEmpty();
  }

  @Test
  void isSilentWhileTheSoundsAreOff() {
    fixture.getEnabled().set(false);

    drag();

    assertThat(fixture.played()).isEmpty();
  }
}

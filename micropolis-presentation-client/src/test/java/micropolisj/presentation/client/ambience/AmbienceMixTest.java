package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.Random;
import micropolisj.foundation.map.CityRect;
import micropolisj.presentation.client.audio.SoundStage;
import org.junit.jupiter.api.Test;

class AmbienceMixTest {
  private static final String TRAFFIC = "traffic";

  private final AmbienceMix mix =
      new AmbienceMix(
          new SingleSounds(
              new RecordingAmbienceOutput(),
              new AmbienceFiles(AmbienceStage.variantsOfAll()),
              new SoundStage(CityRect::new),
              new Random(1)),
          new CarPasses(
              new RecordingAmbienceOutput(),
              new AmbienceFiles(AmbienceStage.variantsOfAll()),
              new SoundStage(CityRect::new),
              new Random(1)));

  @Test
  void addsUpThePowerOfTwoSourcesOfALoop() {
    mix.loop(TRAFFIC, 0.3);
    mix.loop(TRAFFIC, 0.4);

    assertThat(mix.getLoops().get(TRAFFIC)).isCloseTo(0.5f, within(0.001f));
  }

  @Test
  void neverPlaysALoopLouderThanItsFile() {
    mix.loop(TRAFFIC, 0.9);
    mix.loop(TRAFFIC, 0.9);

    assertThat(mix.getLoops().get(TRAFFIC)).isOne();
  }

  @Test
  void leavesOutALoopWithoutALevel() {
    mix.loop(TRAFFIC, 0);

    assertThat(mix.getLoops()).isEmpty();
  }
}

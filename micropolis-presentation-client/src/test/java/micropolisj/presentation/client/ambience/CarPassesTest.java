package micropolisj.presentation.client.ambience;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import java.util.Random;
import micropolisj.foundation.map.CityLocation;
import micropolisj.foundation.map.CityRect;
import micropolisj.presentation.client.audio.SoundStage;
import org.junit.jupiter.api.Test;

class CarPassesTest {
  private static final PassingRoad ROAD =
      new PassingRoad(new CityLocation(0, 0), /* across= */ true);

  private final RecordingAmbienceOutput output = new RecordingAmbienceOutput();
  private final CarPasses cars =
      new CarPasses(
          output,
          new AmbienceFiles(AmbienceStage.variantsOfAll()),
          new SoundStage(() -> new CityRect(0, 0, 40, 30)),
          new Random(1));

  @Test
  void hearsNeverMoreThanThreeAtOnce() {
    // three seconds, shorter than a single car is heard, with a car due at every look
    for (int look = 0; look < 6; look++) {
      cars.advance(Ambience.LOOK_MILLIS, 1);
      cars.offer(600, () -> Optional.of(ROAD));
    }

    assertThat(output.getPasses()).hasSize(3);
  }
}

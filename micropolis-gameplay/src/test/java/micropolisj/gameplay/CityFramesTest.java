package micropolisj.gameplay;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Random;
import java.util.stream.IntStream;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import org.junit.jupiter.api.Test;

/** The frame counter of a city, which dates the moves of its player. */
class CityFramesTest {

  private static final int MORE_THAN_AN_ANIMATION_CYCLE = 961;

  private final City city = new City(new Random(1));

  private void animate(int frames) {
    IntStream.range(0, frames).forEach(i -> city.getSimulation().step().animate());
  }

  private long frames() {
    return city.getSimulation().time().getFrames();
  }

  @Test
  void countsEveryFramePastTheAnimationCycle() {
    animate(MORE_THAN_AN_ANIMATION_CYCLE);

    assertThat(frames()).isEqualTo(MORE_THAN_AN_ANIMATION_CYCLE);
  }

  @Test
  void restoringACheckpointDoesNotTurnTheFramesBack() {
    CityCheckpoint checkpoint = city.getStorage().getCheckpoints().capture();
    animate(5);

    city.getStorage().getCheckpoints().restore(checkpoint);

    assertThat(frames()).isEqualTo(5);
  }

  @Test
  void loadingACityFileDoesNotTurnTheFramesBack() throws IOException {
    byte[] file = city.getStorage().toBytes();
    animate(5);

    city.getStorage().open(new ByteArrayInputStream(file));

    assertThat(frames()).isEqualTo(5);
  }
}

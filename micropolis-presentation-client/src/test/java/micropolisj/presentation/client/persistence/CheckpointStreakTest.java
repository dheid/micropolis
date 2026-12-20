package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Disasters in a row keep the state before the first one. */
class CheckpointStreakTest {
  @TempDir private Path dir;

  @Test
  void keepsTheStateBeforeTheFirstDisasterOfAStreak() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.getCheckpoint().disasterStarting();
    game.getClock().advance(Duration.ofMinutes(2));
    game.getCheckpoint().disasterStarting();

    assertThat(game.getWrites()).hasSize(1);
  }

  @Test
  void keepsTheStateBeforeALaterDisaster() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.getCheckpoint().disasterStarting();
    game.getClock().advance(Duration.ofMinutes(3));
    game.getCheckpoint().disasterStarting();

    assertThat(game.getWrites()).hasSize(2);
  }

  @Test
  void keepsTheStateBeforeADisasterInAnotherCity() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.getCheckpoint().disasterStarting();
    game.playAnotherCity();
    game.getCheckpoint().disasterStarting();

    assertThat(game.getWrites()).hasSize(2);
  }
}

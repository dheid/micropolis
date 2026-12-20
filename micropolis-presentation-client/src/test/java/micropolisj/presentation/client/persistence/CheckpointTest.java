package micropolisj.presentation.client.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CheckpointTest {
  @TempDir private Path dir;

  @Test
  void keepsTheCityAsItIsBeforeTheDisaster() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.getCheckpoint().disasterStarting();
    byte[] before = game.getCity().get().getStorage().toBytes();
    game.finishWrites();

    assertThat(game.file()).hasBinaryContent(before);
  }

  @Test
  void leavesTheFileToTheWriter() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.getCheckpoint().disasterStarting();

    assertThat(game.file()).doesNotExist();
  }

  @Test
  void keepsNothingWhenSwitchedOff() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.switchOff();
    game.getCheckpoint().disasterStarting();

    assertThat(game.getWrites()).isEmpty();
  }

  @Test
  void hasNoCheckpointBeforeADisaster() {
    assertThat(new CheckpointFixture(dir).getCheckpoint().exists()).isFalse();
  }

  @Test
  void hasACheckpointOnceItIsWritten() {
    CheckpointFixture game = new CheckpointFixture(dir);
    game.getCheckpoint().disasterStarting();
    game.finishWrites();

    assertThat(game.getCheckpoint().exists()).isTrue();
  }

  @Test
  void survivesAFolderThatCannotBeWritten() throws IOException {
    CheckpointFixture game = new CheckpointFixture(dir);
    Files.writeString(game.getFolder(), "a file where the folder should be");
    game.getCheckpoint().disasterStarting();
    game.finishWrites();

    assertThat(game.getFolder()).isRegularFile();
  }
}

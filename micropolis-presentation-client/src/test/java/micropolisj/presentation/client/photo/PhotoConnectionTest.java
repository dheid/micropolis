package micropolisj.presentation.client.photo;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import micropolisj.presentation.client.prompt.FakePrompts;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PhotoConnectionTest {
  @TempDir private Path folder;
  private final PhotoMode mode = new PhotoMode();
  private final RecordingPause simulation = new RecordingPause();
  private final FakePrompts prompts = new FakePrompts();
  private final FakePictureFiles files = new FakePictureFiles();

  private void connect() {
    PhotoSaving.connect(
        mode,
        FixedSource.standard(),
        () -> Captions.CITY,
        prompts,
        files,
        simulation,
        Runnable::run,
        Runnable::run);
  }

  @Test
  void haltsTheSimulationWhileTheModeIsOn() {
    connect();

    mode.enter();

    assertThat(simulation.getEvents()).containsExactly(RecordingPause.PAUSED);
  }

  @Test
  void savesAPictureOnTheSaveButton() {
    connect();
    File file = folder.resolve("city.png").toFile();
    files.setPictureToSave(Optional.of(file));

    mode.save();

    assertThat(file).exists();
  }
}

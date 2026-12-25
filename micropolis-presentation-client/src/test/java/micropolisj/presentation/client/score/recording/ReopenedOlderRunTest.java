package micropolisj.presentation.client.score.recording;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** A run that went back by loading an older file ends like one that went back in time. */
class ReopenedOlderRunTest {

  @TempDir private Path dir;

  @Test
  void canNoLongerBeReplayed() {
    SavedTown town = new SavedTown(dir).founded();
    File file = town.getFiles().file("town.cty");
    town.getFiles().saveAs(file);
    town.city().getRun().openedOlderSave();

    assertThat(town.getRecorder().getRecord()).isEmpty();
  }
}

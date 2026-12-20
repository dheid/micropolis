package micropolisj.presentation.client.persistence;

import java.io.IOException;
import java.nio.file.Path;

/** Prepares autosaves for tests of other packages, as the autosave of a running game would. */
public final class AutosaveFixture {
  private AutosaveFixture() {}

  public static void writeAutosave(Path directory, byte[] city) throws IOException {
    new AutosaveFolder(directory).write(city, cityFile -> {});
  }
}

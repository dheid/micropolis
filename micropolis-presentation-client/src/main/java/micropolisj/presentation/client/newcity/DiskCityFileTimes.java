package micropolisj.presentation.client.newcity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

/** When city files on the disk were last written. */
public final class DiskCityFileTimes implements CityFileTimes {
  @Override
  public Optional<Instant> saved(Path path) {
    if (!Files.isRegularFile(path)) {
      return Optional.empty();
    }
    try {
      return Optional.of(Files.getLastModifiedTime(path).toInstant());
    } catch (IOException e) {
      // a file that went away or cannot be read is not offered
      return Optional.empty();
    }
  }
}

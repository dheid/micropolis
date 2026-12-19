package micropolisj.presentation.client.newcity;

import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

/** When city files were last written, so that tests need no files. */
@FunctionalInterface
public interface CityFileTimes {
  /** When the file at {@code path} was last written; empty if there is no such file. */
  Optional<Instant> saved(Path path);
}

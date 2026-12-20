package micropolisj.presentation.client.persistence;

import java.nio.file.Path;

/** The earlier moments of a city as they were at one point, not yet written. */
@FunctionalInterface
public interface KeptTimeline {

  /** The file next to a city file that keeps its timeline. */
  static Path fileOf(Path cityFile) {
    return cityFile.resolveSibling(cityFile.getFileName() + ".history");
  }

  /** Writes them next to the city file, which must hold the city of that point. */
  void keepNextTo(Path cityFile);
}

package micropolisj.presentation.client.persistence;

import java.nio.file.Path;
import lombok.RequiredArgsConstructor;

/**
 * The files next to a city file that hold more of the city than the city file does; they move with
 * it when the game renames it.
 */
@RequiredArgsConstructor
public enum CompanionFile {
  /** The earlier moments of the city. */
  TIMELINE(".history"),
  /** The moves of the run of the city. */
  MOVES(".moves");

  private final String ending;

  /** The file of this kind that belongs to the city file. */
  public Path nextTo(Path cityFile) {
    return cityFile.resolveSibling(cityFile.getFileName() + ending);
  }
}

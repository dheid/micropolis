package micropolisj.presentation.client.persistence;

import java.nio.file.Path;

/** Keeps the earlier moments of a city next to its city file. */
public interface TimelineStore {

  /** The city was saved in the file. */
  void saved(Path cityFile);

  /** The city was just opened from the file. */
  void opened(Path cityFile);
}

package micropolisj.presentation.client.persistence;

import java.nio.file.Path;

/**
 * Keeps what the game knows of a city besides its city file next to that file: its earlier moments
 * and the moves of its run.
 */
public interface TimelineStore {

  /** Keeps nothing. */
  TimelineStore NONE =
      new TimelineStore() {
        @Override
        public KeptTimeline snapshot() {
          return cityFile -> {};
        }

        @Override
        public void saved(Path cityFile) {
          // nothing to keep
        }

        @Override
        public void opened(Path cityFile) {
          // nothing to take up
        }
      };

  /** The moments kept of the city played now, to be written later. */
  KeptTimeline snapshot();

  /** The city was saved in the file. */
  void saved(Path cityFile);

  /** The city was just opened from the file. */
  void opened(Path cityFile);
}

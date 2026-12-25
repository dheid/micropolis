package micropolisj.presentation.client.persistence;

import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.run.CityRun;
import org.jspecify.annotations.Nullable;

/**
 * Remembers how far each run had come when its city was last written, so that a city that is opened
 * from an older file counts as brought back in time.
 */
public interface SeenRunMemory {

  /**
   * Compares the run of a city that was just read with what is remembered, before the city is
   * played.
   *
   * @return completes on the thread of the user interface once the run has the aid it gets
   */
  CompletionStage<@Nullable Void> opened(CityRun run);

  /**
   * Takes down how far the run is now, as its city is about to be written.
   *
   * @return remembers that, to be run on the thread of the user interface once the city is written
   */
  Runnable saving(CityRun run);
}

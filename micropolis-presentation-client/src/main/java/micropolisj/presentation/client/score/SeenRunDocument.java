package micropolisj.presentation.client.score;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * The part of the file that keeps how far the runs had come, read by itself.
 *
 * @param seenRuns the runs, missing in a file of an earlier game
 */
record SeenRunDocument(@Nullable List<SeenRun> seenRuns) {

  /** The runs of the file. */
  List<SeenRun> runs() {
    return seenRuns == null ? List.of() : seenRuns;
  }
}

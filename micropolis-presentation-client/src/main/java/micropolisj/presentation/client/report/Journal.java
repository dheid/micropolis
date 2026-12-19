package micropolisj.presentation.client.report;

import com.google.common.collect.EvictingQueue;
import com.google.common.collect.Queues;
import java.util.Queue;

/**
 * The last lines of something that goes on while the game runs; the oldest fall out. Any thread may
 * write to it, because the log does.
 */
public final class Journal {

  private final Queue<String> lines;

  /**
   * @param limit how many lines are kept
   */
  public Journal(int limit) {
    lines = Queues.synchronizedQueue(EvictingQueue.create(limit));
  }

  public void note(String line) {
    lines.add(line);
  }

  /** The lines, oldest first. */
  public String text() {
    return String.join("\n", lines.toArray(new String[0]));
  }
}

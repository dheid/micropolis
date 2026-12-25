package micropolisj.presentation.client.score.keeping;

import java.util.List;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;

/** Where a keeper enters results. */
public interface ScoreList {

  /** The results of the board, the best first. */
  List<ScoreEntry> entries(ScoreBoard board);

  /** Takes up a result. */
  void add(ScoreEntry entry);

  /** Keeps the results as they are now. */
  void save();
}

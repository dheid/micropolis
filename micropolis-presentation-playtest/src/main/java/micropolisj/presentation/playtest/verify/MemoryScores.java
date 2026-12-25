package micropolisj.presentation.playtest.verify;

import java.util.List;
import micropolisj.presentation.client.score.LocalScores;
import micropolisj.presentation.client.score.ScoreBoard;
import micropolisj.presentation.client.score.ScoreEntry;
import micropolisj.presentation.client.score.keeping.ScoreList;

/** A list that is kept nowhere. */
final class MemoryScores implements ScoreList {

  private final LocalScores scores = new LocalScores();

  @Override
  public List<ScoreEntry> entries(ScoreBoard board) {
    return scores.entries(board);
  }

  @Override
  public void add(ScoreEntry entry) {
    scores.add(entry);
  }

  @Override
  public void save() {
    // the list lives as long as the check of its record
  }
}

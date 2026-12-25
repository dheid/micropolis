package micropolisj.presentation.client.score.listing;

import java.util.Optional;
import micropolisj.presentation.client.score.ScoreEntry;

/** The online part of a game that was built without the keys of the lists: nothing at all. */
public enum NoOnlineResults implements OnlineResults {
  NONE;

  @Override
  public Optional<String> word(ScoreEntry entry) {
    return Optional.empty();
  }

  @Override
  public Optional<OnlineNote> detail(ScoreEntry entry) {
    return Optional.empty();
  }

  @Override
  public Runnable subscribe(Runnable listener) {
    return () -> {};
  }
}

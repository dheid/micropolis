package micropolisj.presentation.client.score.keeping;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.replay.RunRecord;

/**
 * Keeps the record of the run as it is when a result enters the list, because the city goes on
 * afterwards. It hears of the result at once, on the thread that changes the city.
 */
@RequiredArgsConstructor
public final class RecordAtMark implements Consumer<EnteredResult> {

  /** The list the result entered. */
  private final KeptScores scores;

  /** The record of the run as it stands, empty if its log is closed. */
  private final Supplier<Optional<RunRecord>> record;

  @Override
  public void accept(EnteredResult result) {
    scores.getRecords().keep(result.entry(), record.get(), scores.list().getSubmissions().all());
  }
}

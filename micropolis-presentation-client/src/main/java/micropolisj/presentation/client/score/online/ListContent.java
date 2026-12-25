package micropolisj.presentation.client.score.online;

import java.time.Instant;

/** What a file of the online lists holds. */
public sealed interface ListContent permits ListSummary, ListPage, RunStatus {

  /** The path of the file below the folder of the lists, so that it cannot stand for another. */
  String path();

  /** When the checker last changed it. */
  Instant updated();
}

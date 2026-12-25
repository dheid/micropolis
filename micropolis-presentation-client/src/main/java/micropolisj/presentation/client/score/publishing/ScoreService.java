package micropolisj.presentation.client.score.publishing;

import java.util.concurrent.CompletionStage;

/** The server of the online lists. No method waits for it. */
public interface ScoreService {

  /** Sends a run. */
  CompletionStage<ServerAnswer> submit(ScoreParcel parcel);

  /** Asks to remove a run. */
  CompletionStage<ServerAnswer> delete(String id, String deletionKey);

  /** Asks what became of a run. */
  CompletionStage<RunCheck> status(String id);
}

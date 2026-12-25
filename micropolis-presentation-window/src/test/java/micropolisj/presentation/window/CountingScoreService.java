package micropolisj.presentation.window;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import micropolisj.presentation.client.score.publishing.ScoreParcel;
import micropolisj.presentation.client.score.publishing.ScoreService;
import micropolisj.presentation.client.score.publishing.ServerAnswer;

/** A score server that notes every request and has checked nothing yet. */
@RequiredArgsConstructor
final class CountingScoreService implements ScoreService {

  private final List<String> requests;

  @Override
  public CompletionStage<ServerAnswer> submit(ScoreParcel parcel) {
    requests.add("submit");
    return CompletableFuture.completedFuture(ServerAnswer.TAKEN);
  }

  @Override
  public CompletionStage<ServerAnswer> delete(String id, String deletionKey) {
    requests.add("delete");
    return CompletableFuture.completedFuture(ServerAnswer.TAKEN);
  }

  @Override
  public CompletionStage<RunCheck> status(String id) {
    requests.add("status");
    return CompletableFuture.completedFuture(new RunCheck(CheckState.BEING_CHECKED, null));
  }
}

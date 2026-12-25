package micropolisj.presentation.client.score.sharing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import lombok.Getter;
import lombok.Setter;
import micropolisj.presentation.client.score.publishing.CheckState;
import micropolisj.presentation.client.score.publishing.RunCheck;
import micropolisj.presentation.client.score.publishing.ScoreParcel;
import micropolisj.presentation.client.score.publishing.ScoreService;
import micropolisj.presentation.client.score.publishing.ServerAnswer;
import org.jspecify.annotations.Nullable;

/** A server that counts every request and answers as the test says. */
final class FakeServer implements ScoreService {

  /** Every request in the order it arrived, such as {@code status <id>}. */
  @Getter private final List<String> requests = new ArrayList<>();

  @Getter private final List<ScoreParcel> sent = new ArrayList<>();

  private final Map<String, RunCheck> states = new HashMap<>();

  @Setter private ServerAnswer answer = ServerAnswer.TAKEN;

  @Setter private RunCheck otherwise = new RunCheck(CheckState.BEING_CHECKED, null);

  /** What a submission waits for, done unless the test holds it back. */
  @Setter
  private CompletableFuture<@Nullable Void> arrival = CompletableFuture.completedFuture(null);

  void answerStatus(String id, RunCheck check) {
    states.put(id, check);
  }

  @Override
  public CompletionStage<ServerAnswer> submit(ScoreParcel parcel) {
    requests.add("submit " + parcel.id());
    sent.add(parcel);
    return arrival.thenApply(nothing -> answer);
  }

  @Override
  public CompletionStage<ServerAnswer> delete(String id, String deletionKey) {
    requests.add("delete " + id);
    return CompletableFuture.completedFuture(answer);
  }

  @Override
  public CompletionStage<RunCheck> status(String id) {
    requests.add("status " + id);
    return CompletableFuture.completedFuture(states.getOrDefault(id, otherwise));
  }
}

package micropolisj.presentation.client.score.publishing;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import lombok.Getter;
import lombok.Setter;

/** A server that notes what it is sent and answers as the test says. */
final class FakeService implements ScoreService {

  @Getter private final List<ScoreParcel> sent = new ArrayList<>();

  @Setter private ServerAnswer answer = ServerAnswer.TAKEN;

  /** Runs while a parcel arrives. */
  @Setter private Consumer<ScoreParcel> arrival = parcel -> {};

  @Override
  public CompletionStage<ServerAnswer> submit(ScoreParcel parcel) {
    sent.add(parcel);
    arrival.accept(parcel);
    return CompletableFuture.completedFuture(answer);
  }

  @Override
  public CompletionStage<ServerAnswer> delete(String id, String deletionKey) {
    return CompletableFuture.completedFuture(answer);
  }

  @Override
  public CompletionStage<RunCheck> status(String id) {
    return CompletableFuture.completedFuture(new RunCheck(CheckState.UNKNOWN, null));
  }
}

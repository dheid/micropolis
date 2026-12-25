package micropolisj.presentation.window;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.run.CityRun;
import micropolisj.presentation.client.persistence.SeenRunMemory;
import org.jspecify.annotations.Nullable;

/** A memory of runs that forgets everything. */
final class ForgottenRuns implements SeenRunMemory {

  @Override
  public CompletionStage<@Nullable Void> opened(CityRun run) {
    return completedStage(null);
  }

  @Override
  public Runnable saving(CityRun run) {
    return () -> {};
  }
}

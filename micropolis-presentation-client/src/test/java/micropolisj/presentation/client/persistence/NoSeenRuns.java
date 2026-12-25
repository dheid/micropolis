package micropolisj.presentation.client.persistence;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.concurrent.CompletionStage;
import micropolisj.gameplay.run.CityRun;
import org.jspecify.annotations.Nullable;

/** A memory of runs that forgets everything. */
public final class NoSeenRuns implements SeenRunMemory {

  /** What is kept about city files, without a memory of runs. */
  public static CityMemories memories(RecentCityRecorder recent, TimelineStore timelines) {
    return new CityMemories(recent, timelines, new NoSeenRuns());
  }

  @Override
  public CompletionStage<@Nullable Void> opened(CityRun run) {
    return completedStage(null);
  }

  @Override
  public Runnable saving(CityRun run) {
    return () -> {};
  }
}

package micropolisj.presentation.client.score.keeping;

import static java.util.concurrent.CompletableFuture.completedStage;

import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.run.CityRun;
import micropolisj.gameplay.run.RunState;
import micropolisj.presentation.client.persistence.SeenRunMemory;
import org.jspecify.annotations.Nullable;

/** The runs seen, kept in the file of the highscores. */
@RequiredArgsConstructor(access = AccessLevel.PUBLIC)
public final class KeptSeenRuns implements SeenRunMemory {

  private final KeptScores scores;

  /** The thread of the user interface, which alone uses the list and changes the run. */
  private final Executor ui;

  @Override
  public CompletionStage<@Nullable Void> opened(CityRun run) {
    Optional<RunState> state = run.getState();
    if (state.isEmpty()) {
      return completedStage(null);
    }
    RunState opened = state.orElseThrow();
    return scores.onceRead(
        list -> {
          if (list.getSeenRuns().isBehind(opened.id(), opened.years().size())) {
            run.openedOlderSave();
          }
        },
        ui);
  }

  @Override
  public Runnable saving(CityRun run) {
    Optional<RunState> state = run.getState();
    if (state.isEmpty()) {
      return () -> {};
    }
    long id = state.orElseThrow().id();
    int years = state.orElseThrow().years().size();
    return () ->
        scores.onceRead(
            list -> {
              if (list.getSeenRuns().keep(id, years)) {
                scores.save();
              }
            },
            ui);
  }

  /** As {@link #saving}, for a city that is written away from the user interface. */
  public Runnable savingElsewhere(CityRun run) {
    Runnable written = saving(run);
    return () -> ui.execute(written);
  }
}

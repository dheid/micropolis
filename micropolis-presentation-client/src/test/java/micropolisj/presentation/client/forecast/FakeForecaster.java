package micropolisj.presentation.client.forecast;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import lombok.Getter;
import micropolisj.gameplay.checkpoint.CityCheckpoint;
import micropolisj.gameplay.tool.ToolResult;

/** Remembers what it was asked and answers when the test says so. */
@Getter
final class FakeForecaster implements Forecaster {
  static final ForecastOutcome OUTCOME = ForecastOutcome.notApplied(ToolResult.NONE);

  private final List<Placement> placements = new ArrayList<>();
  private final List<CompletableFuture<ForecastOutcome>> answers = new ArrayList<>();

  @Override
  public CompletableFuture<ForecastOutcome> forecast(
      CityCheckpoint checkpoint, Placement placement, int weeks) {
    CompletableFuture<ForecastOutcome> answer = new CompletableFuture<>();
    placements.add(placement);
    answers.add(answer);
    return answer;
  }

  void finish() {
    answers.getLast().complete(OUTCOME);
  }

  void breakDown() {
    answers.getLast().completeExceptionally(new IllegalStateException("no forecast"));
  }
}

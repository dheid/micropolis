package micropolisj.presentation.playtest.answer;

import java.util.List;
import micropolisj.presentation.playtest.answer.budget.BudgetReport;
import org.jspecify.annotations.Nullable;

/** How far a step command came and what happened on the way. */
public record StepOutcome(
    int steps,
    String stoppedBy,
    StatusChanges changes,
    @Nullable List<CityEvent> events,
    @Nullable Integer moreEvents,
    @Nullable BudgetReport budget) {
  // Copies the collections, so that an answer does not change after it was made.
  public StepOutcome {
    events = events == null ? null : List.copyOf(events);
  }
}

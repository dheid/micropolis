package micropolisj.playtest;

import java.util.List;
import org.jspecify.annotations.Nullable;

/** How far a step command came and what happened on the way. */
record StepOutcome(
    int steps,
    String stoppedBy,
    StatusChanges changes,
    @Nullable List<CityEvent> events,
    @Nullable Integer moreEvents,
    @Nullable BudgetReport budget) {}

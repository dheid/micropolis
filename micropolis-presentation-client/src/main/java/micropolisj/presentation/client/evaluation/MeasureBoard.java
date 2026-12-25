package micropolisj.presentation.client.evaluation;

import java.util.List;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.view.CityEventSource;

/**
 * The chosen measures of one city, for a front end to draw. The values must follow the city before
 * anyone subscribes here, so that they are new when the subscriber is told of an evaluation.
 */
@RequiredArgsConstructor
public final class MeasureBoard {
  private final ChosenMeasures chosen;
  private final YearlyValues values;
  private final CityEventSource events;

  public List<MeasureStanding> standings() {
    return chosen.standings(values);
  }

  /** Has {@code listener} called whenever the standings may have changed; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    EvaluationListener city = new EvaluationListener(listener);
    events.subscribe(city);
    Runnable forgetChoices = chosen.subscribe(listener);
    return () -> {
      events.unsubscribe(city);
      forgetChoices.run();
    };
  }
}

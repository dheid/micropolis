package micropolisj.presentation.playtest;

import java.util.Set;
import lombok.RequiredArgsConstructor;
import micropolisj.presentation.playtest.answer.ActionOutcome;
import micropolisj.presentation.playtest.command.ForecastCommand;
import micropolisj.presentation.playtest.command.StepCommand;
import micropolisj.presentation.playtest.forecast.Forecast;
import micropolisj.presentation.playtest.protocol.CommandException;

/**
 * Runs two copies of the played city on, one with an action and one without, so that the tester
 * sees what the action changes before taking it. The city of the session is not touched.
 */
@RequiredArgsConstructor
final class Forecasts {

  /** The longest forecast, because two cities are advanced for it. */
  static final int MAX_STEPS = 10_000;

  private final CityHistory history;

  Forecast forecast(ForecastCommand command) throws CommandException {
    int steps = Range.require(command.steps(), 1, MAX_STEPS);
    PlaytestSession without = history.replay();
    PlaytestSession with = history.replay();
    ActionOutcome action = (ActionOutcome) with.execute(command.action());
    StepCommand advance = new StepCommand(steps, Set.of());
    without.execute(advance);
    with.execute(advance);
    return Forecast.comparing(action.outcome(), steps, without.outlook(), with.outlook());
  }
}

package micropolisj.presentation.window;

import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import java.util.function.Supplier;
import kotlin.Unit;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.evaluation.ChosenMeasures;
import micropolisj.presentation.client.evaluation.MeasuredCity;
import micropolisj.presentation.compose.dialog.DialogHost;
import micropolisj.presentation.compose.evaluation.PlayerMeasures;

/** Puts together what the player's measures of success need from the window and a city. */
final class Measures {
  private Measures() {}

  /**
   * The player's choice of measures, the same for all cities.
   *
   * @param pause halts the simulation while the dialog of the choice is open
   */
  static PlayerMeasures ofPlayer(
      DialogHost dialogs, Consumer<Supplier<CompletionStage<Unit>>> pause) {
    return new PlayerMeasures(new ChosenMeasures(JavaPreferenceStore.ofPlayer()), dialogs, pause);
  }

  /** The parts of a city that the measures are read from. */
  static MeasuredCity partsOf(
      SimulationTime time, CityEval evaluation, BudgetView budget, CityEventSource events) {
    return new MeasuredCity(time, evaluation, evaluation.getAverages(), budget, events);
  }
}

package micropolisj.presentation.client.scenario;

import java.util.Optional;
import java.util.function.Supplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import micropolisj.gameplay.evaluation.CityEval;
import micropolisj.gameplay.setting.GameMode;
import micropolisj.gameplay.view.CityEventSource;

/**
 * The card of the scenario of one city as the side panel shows it: always in the modern mode, in
 * the classic mode only while the player wants to see the goal of a scenario.
 */
@RequiredArgsConstructor
public final class ScenarioCardBoard {
  private final ScenarioCardModel model;
  private final Supplier<GameMode> mode;

  @Getter private final ScenarioCardDisplay display;

  /**
   * The card of the city whose {@code evaluation} judges its scenario.
   *
   * @param mode the mode the city is in
   */
  public static ScenarioCardBoard forCity(
      CityEval evaluation,
      CityEventSource events,
      Supplier<GameMode> mode,
      ScenarioCardDisplay display) {
    ScenarioCardModel model =
        new ScenarioCardModel(
            evaluation.getScenario()::getProgress,
            evaluation::standing,
            evaluation::getCityPop,
            events);
    return new ScenarioCardBoard(model, mode, display);
  }

  /** What the card says now; empty if there is no card to show. */
  public Optional<ScenarioCardRow> row() {
    if (mode.get() != GameMode.MODERN && !display.isShownInClassic()) {
      return Optional.empty();
    }
    return model.card().map(ScenarioCardTexts::rowOf);
  }

  /** Has {@code listener} called whenever the card may have changed; returns the undo. */
  public Runnable subscribe(Runnable listener) {
    Runnable forgetCity = model.subscribe(listener);
    Runnable forgetDisplay = display.subscribe(listener);
    return () -> {
      forgetCity.run();
      forgetDisplay.run();
    };
  }
}

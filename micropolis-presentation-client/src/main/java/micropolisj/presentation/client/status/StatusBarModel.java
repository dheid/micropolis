package micropolisj.presentation.client.status;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.Getter;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.text.GameFormats;

/**
 * What the status bar shows: name, category and game level, date, funds, change of the funds,
 * population and the speed the game runs at, as the texts of the player's locale. A front end
 * subscribes and shows them again after every change.
 */
@Getter
public final class StatusBarModel {
  private final List<Runnable> subscribers = new CopyOnWriteArrayList<>();

  /** The name of the city, empty for a city that has none yet. */
  private String cityName = "";

  private String date = "";
  private String funds = "";
  private String cashFlow = "";

  /** Whether the funds grew (1), shrank (-1) or stayed (0) in the last year. */
  private int cashFlowTrend;

  private String population = "";

  /** The category of the city, as the evaluation names it. */
  private String cityClass = "";

  /** The game level the city is played at. */
  private String gameLevel = "";

  private Speed speed = Speed.PAUSED;

  public void showCensus(SimulationTime time, int cityPopulation) {
    date = GameFormats.date(time.getCityTime());
    population =
        NumberFormat.getInstance(Locale.getDefault(Locale.Category.FORMAT)).format(cityPopulation);
    changed();
  }

  public void showFunds(BudgetView budget) {
    funds = GameFormats.funds(budget.getTotalFunds());
    cashFlow = GameFormats.fundsChange(budget.getCashFlow());
    cashFlowTrend = Integer.signum(budget.getCashFlow());
    changed();
  }

  /** Shows the category of the city and the game level of {@code evaluation}. */
  public void showRank(EvaluationModel evaluation) {
    cityClass = evaluation.getCityClassText();
    gameLevel = evaluation.getGameLevelText();
    changed();
  }

  /** Shows the name of the city, or none for a city that has no name yet. */
  public void showName(Optional<String> name) {
    cityName = name.orElse("");
    changed();
  }

  /**
   * Shows the speed the game runs at: the chosen one, or the pause while the game waits for the
   * player to come back.
   */
  public void showSpeed(Speed chosen, boolean waiting) {
    speed = waiting ? Speed.PAUSED : chosen;
    changed();
  }

  /** Calls {@code subscriber} after every change; the result ends the subscription. */
  public Runnable subscribe(Runnable subscriber) {
    subscribers.add(subscriber);
    return () -> subscribers.remove(subscriber);
  }

  private void changed() {
    subscribers.forEach(Runnable::run);
  }
}

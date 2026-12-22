package micropolisj.presentation.client.status;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import lombok.AccessLevel;
import lombok.Getter;
import micropolisj.gameplay.economy.BudgetView;
import micropolisj.gameplay.setting.Speed;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.setting.MapLight;
import micropolisj.presentation.client.text.GameFormats;
import micropolisj.presentation.client.text.LocalizedNumbers;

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

  /** Whether the game saves battery, which makes the picture move less smoothly. */
  private boolean batterySaving;

  @Getter(AccessLevel.NONE)
  private LightSwitch lightSwitch = new LightSwitch(MapLight.TIME_OF_DAY, /* changeable= */ false);

  @Getter(AccessLevel.NONE)
  private boolean progressShown;

  @Getter(AccessLevel.NONE)
  private int rankClass;

  // What the census showed last: the simulation reports every tick, but the city time changes only
  // every few steps, so the texts are formatted again only when one of the three changed.
  @Getter(AccessLevel.NONE)
  private ShownCensus census = new ShownCensus(-1, -1, /* locale= */ null);

  public void showCensus(SimulationTime time, int cityPopulation) {
    int cityTime = time.getCityTime();
    ShownCensus next = new ShownCensus(cityTime, cityPopulation, Locale.getDefault());
    if (next.equals(census)) {
      return;
    }
    census = next;
    date = GameFormats.date(cityTime);
    population = LocalizedNumbers.number(cityPopulation);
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
    String newCityClass = evaluation.getCityClassText();
    String newGameLevel = evaluation.getGameLevelText();
    if (newCityClass.equals(cityClass) && newGameLevel.equals(gameLevel)) {
      return;
    }
    cityClass = newCityClass;
    rankClass = evaluation.getCityClass();
    gameLevel = newGameLevel;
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

  /** Shows whether the game saves battery, so that the player sees why the picture changed. */
  public void showBatterySaving(boolean saving) {
    if (saving != batterySaving) {
      batterySaving = saving;
      changed();
    }
  }

  /** Shows the light of the map; the classic mode has no light effects, so none to choose. */
  public void showLight(MapLight shown, boolean changeable) {
    LightSwitch next = new LightSwitch(shown, changeable);
    if (!next.equals(lightSwitch)) {
      lightSwitch = next;
      changed();
    }
  }

  /** The light of the map the switch shows as chosen. */
  public MapLight getLight() {
    return lightSwitch.light();
  }

  /** Whether the player can choose another light. */
  public boolean isLightChangeable() {
    return lightSwitch.changeable();
  }

  /** Switches the progress to the next city class on or off. */
  public void showCityClassProgress(boolean shown) {
    if (shown != progressShown) {
      progressShown = shown;
      changed();
    }
  }

  /** The progress to the next city class; empty while switched off or without a target. */
  public Optional<CityClassProgress> getProgress() {
    return progressShown
        ? CityClassProgress.towardsNext(rankClass, census.population())
        : Optional.empty();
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

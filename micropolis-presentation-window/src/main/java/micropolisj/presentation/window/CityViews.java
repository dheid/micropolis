package micropolisj.presentation.window;

import java.util.concurrent.Executor;
import java.util.function.Supplier;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.setting.CityRule;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.forecast.OneCard;
import micropolisj.presentation.client.forecast.PreviewMode;
import micropolisj.presentation.client.forecast.ToolForecast;
import micropolisj.presentation.client.goal.GoalBoard;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.hint.Hints;
import micropolisj.presentation.client.hint.WatchedCity;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.scenario.ScenarioCardBoard;
import micropolisj.presentation.client.score.keeping.ScoreKeeper;
import micropolisj.presentation.client.score.keeping.WatchedRun;
import micropolisj.presentation.client.setting.UserSettings;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.client.text.HousingWording;
import micropolisj.presentation.client.tutorial.Tutorial;
import micropolisj.presentation.compose.demand.DemandGaugePanel;
import micropolisj.presentation.compose.graph.GraphPanel;
import micropolisj.presentation.compose.map.CityMapState;
import micropolisj.presentation.compose.sidepanel.SidePanel;

/** The components that show the city being played. */
record CityViews(
    CityMapState map,
    MiniMapModel miniMap,
    SidePanel sidePanel,
    DemandGaugePanel demand,
    GraphBoard graphs,
    NotificationBoard notification,
    MessageLog messages,
    StatusBarModel status,
    TileAnimation animation,
    Tutorial tutorial,
    Hints hints,
    PreviewMode previews,
    ScoreKeeper highscores) {

  /**
   * Forecasts buildings before they are built, if the player wants that, and shows the forecast on
   * a card of the map.
   *
   * @param background computes the forecasts
   * @param ui the thread that changes the city, which gets the results
   */
  static PreviewMode previews(
      Supplier<City> played,
      UserSettings settings,
      CityMapState map,
      Executor background,
      Executor ui) {
    PreviewMode previews =
        new PreviewMode(
            () -> settings.getOptions().isPreviewOn(played.get().getSettings().getOptions().mode()),
            () -> played.get().getStorage().getCheckpoints().captureForCopy(),
            new ToolForecast(background),
            ui);
    OneCard.between(previews, map.getQuery());
    map.setPreviews(previews);
    return previews;
  }

  /** The graphs of a city, as the window folds them below the map. */
  static GraphPanel graphs(City city, InterfaceTheme theme, float zoom) {
    GraphPanel panel =
        new GraphPanel(
            city.getHistory(),
            city.getCityEvents(),
            GraphBoard.modeOf(city.getSettings()),
            theme,
            zoom);
    panel.getBoard().setHousingWording(HousingWording.forCity(city::getSettings));
    return panel;
  }

  /**
   * Shows the evaluation, the chronicle, the scenario, the goals and the measures of the city in
   * the side panel and lets its small map remember how each year of the city starts and tell its
   * months apart.
   */
  static void showBeside(SidePanel panel, MiniMapModel miniMap, City city) {
    miniMap
        .getYearStart()
        .follow(
            city.getMapSource(), city.getCityEvents(), city.getSimulation().time()::getCityTime);
    miniMap.getSearches().setCityTime(city.getSimulation().time()::getCityTime);
    miniMap
        .getSearches()
        .setRailsCountAsRoads(
            () -> city.getSettings().getOptions().has(CityRule.RAILS_COUNT_AS_ROADS));
    panel.setCity(
        EvaluationModel.create(city.getEvaluation(), city.getSettings(), city.getCensus()),
        city.getCityEvents(),
        city.getHistory().getChronicle(),
        goals(city),
        scenarioCard(panel, city),
        Measures.partsOf(
            city.getSimulation().time(),
            city.getEvaluation(),
            city.getBudget(),
            city.getCityEvents()));
  }

  /** The card of the scenario of a city, for the side panel, shown as that panel shows it. */
  static ScenarioCardBoard scenarioCard(SidePanel panel, City city) {
    return ScenarioCardBoard.forCity(
        city.getEvaluation(),
        city.getCityEvents(),
        () -> city.getSettings().getOptions().mode(),
        panel.getScenarioCard());
  }

  /** The goals of a city, for the side panel and the dialog. */
  static GoalBoard goals(City city) {
    return new GoalBoard(
        city.getSettings(), city.getEvaluation().getScenario()::getProgress, city.getCityEvents());
  }

  /** The parts of a city that the first-time hints watch. */
  static WatchedCity watched(City city) {
    return new WatchedCity(
        city.getCityMap(),
        city.getZoneQuery(),
        () -> city.getBudget().getTotalFunds(),
        () -> city.getSimulation().time().getCityTime(),
        () -> city.getCensus().getTrips().getTripsWithoutDestination(),
        () -> city.getSettings().getOptions(),
        city.getCityEvents());
  }

  /** The parts of the city that its results are read from. */
  static WatchedRun watchedRun(City city, StatusBarModel status) {
    return WatchedRun.ofParts(
        city.getCityEvents(),
        city.getRun(),
        city.getEvaluation(),
        city.getSimulation().time(),
        status::getCityName,
        city.getHistory().getChronicle(),
        city.getBudget(),
        city.getSettings());
  }

  /** Shows another city; afterwards none of the views keeps the previous one alive. */
  void show(City city) {
    tutorial.cityReplaced();
    previews.dismiss();
    MapSource shown = animation.gate(city.getMapSource());
    map.showCity(shown);
    miniMap.showCity(shown); // must change the mini map after the large map
    showBeside(sidePanel, miniMap, city);
    demand.setCity(city.getDemand(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings()));
    graphs.setHousingWording(HousingWording.forCity(city::getSettings));
    graphs.showCity(city.getHistory(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings()));
    notification.showCity(shown);
    messages.startCity(city.getSimulation().time()::getCityTime);
    // after the notice of the city before is closed, which would delay the first hint
    hints.follow(watched(city));
    highscores.follow(watchedRun(city, status));
    showStatus(city);
  }

  /** Fills the status bar, which would otherwise stay empty until the simulation steps. */
  void showStatus(City city) {
    showCensus(city);
    status.showFunds(city.getBudget());
  }

  /**
   * Shows the date, which the map learns from so that the zones that got power glow, the
   * population, the category and the game level of the city, and the mood of the colors of the map
   * from the city score.
   */
  void showCensus(City city) {
    status.showCensus(city.getSimulation().time(), city.getPopulation().getAsInt());
    map.showDate();
    map.showMood(city.getEvaluation().getCityScore());
    status.showRank(
        new EvaluationModel(
            city.getEvaluation(), () -> city.getSettings().getOptions().gameLevel()));
  }
}

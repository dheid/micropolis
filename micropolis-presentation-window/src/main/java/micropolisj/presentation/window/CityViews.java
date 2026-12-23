package micropolisj.presentation.window;

import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.simulation.SimulationTime;
import micropolisj.presentation.client.evaluation.EvaluationModel;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.map.TileAnimation;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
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
    Tutorial tutorial) {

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

  /** Shows another city; afterwards none of the views keeps the previous one alive. */
  void show(City city) {
    tutorial.cityReplaced();
    MapSource shown = animation.gate(city.getMapSource());
    map.showCity(shown);
    miniMap.showCity(shown); // must change the mini map after the large map
    sidePanel.setCity(
        EvaluationModel.create(city.getEvaluation(), city.getSettings(), city.getCensus()),
        city.getCityEvents(),
        city.getHistory().getChronicle());
    demand.setCity(city.getDemand(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings()));
    graphs.setHousingWording(HousingWording.forCity(city::getSettings));
    graphs.showCity(city.getHistory(), city.getCityEvents(), GraphBoard.modeOf(city.getSettings()));
    notification.showCity(shown);
    SimulationTime time = city.getSimulation().time();
    messages.startCity(time::getCityTime);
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

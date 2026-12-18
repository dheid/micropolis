package micropolisj.presentation.window;

import java.util.function.BiConsumer;
import micropolisj.foundation.setting.InterfaceTheme;
import micropolisj.foundation.view.MapSource;
import micropolisj.gameplay.City;
import micropolisj.gameplay.DemandView;
import micropolisj.gameplay.view.CityEventSource;
import micropolisj.presentation.client.graph.GraphBoard;
import micropolisj.presentation.client.minimap.MiniMapModel;
import micropolisj.presentation.client.notification.MessageLog;
import micropolisj.presentation.client.notification.NotificationBoard;
import micropolisj.presentation.client.status.StatusBarModel;
import micropolisj.presentation.compose.evaluation.EvaluationPanel;
import micropolisj.presentation.compose.graph.GraphPanel;
import micropolisj.subsystem.render.MicropolisDrawingArea;

/** The components that show the city being played. */
record CityViews(
    MicropolisDrawingArea map,
    MiniMapModel miniMap,
    EvaluationPanel evaluation,
    BiConsumer<DemandView, CityEventSource> demand,
    GraphBoard graphs,
    NotificationBoard notification,
    MessageLog messages,
    StatusBarModel status) {

  /** The graphs of a city, as the window folds them below the map. */
  static GraphPanel graphs(City city, InterfaceTheme theme, float zoom) {
    return new GraphPanel(city.getHistory(), city.getCityEvents(), theme, zoom);
  }

  /** Shows another city; afterwards none of the views keeps the previous one alive. */
  void show(City city) {
    MapSource shown = city.getMapSource();
    map.setCity(shown);
    miniMap.showCity(shown); // must change the mini map after the drawing area
    evaluation.setCity(
        city.getEvaluation(),
        () -> city.getSettings().getOptions().gameLevel(),
        city.getCityEvents());
    demand.accept(city.getDemand(), city.getCityEvents());
    graphs.showCity(city.getHistory(), city.getCityEvents());
    notification.showCity(shown);
    messages.clear();
    showStatus(city);
  }

  /** Fills the status bar, which would otherwise stay empty until the simulation steps. */
  void showStatus(City city) {
    status.showCensus(city.getSimulation().time(), city.getPopulation().getAsInt());
    status.showFunds(city.getBudget());
  }
}
